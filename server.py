from flask import Flask, request, jsonify, send_from_directory
import psycopg2
import os

app = Flask(__name__)

DATABASE_URL = os.environ.get('DATABASE_URL')

def get_connection():
    return psycopg2.connect(DATABASE_URL, sslmode='require')

@app.route('/')
def index():
    return send_from_directory('.', 'index.html')

@app.route('/<path:path>')
def static_files(path):
    return send_from_directory('.', path)

@app.route('/save', methods=['POST'])
def save():
    data = request.json
    conn = get_connection()
    cur = conn.cursor()
    cur.execute('DELETE FROM tableau;')
    for row in data['rows']:
        cur.execute(
            'INSERT INTO tableau (provenance, argent, raison, depenses) VALUES (%s, %s, %s, %s)',
            row
        )
    conn.commit()
    cur.close()
    conn.close()
    return jsonify({'status': 'OK'})

@app.route('/load', methods=['GET'])
def load():
    conn = get_connection()
    cur = conn.cursor()
    cur.execute('SELECT provenance, argent, raison, depenses FROM tableau;')
    rows = cur.fetchall()
    cur.close()
    conn.close()
    return jsonify({'rows': rows})

@app.route('/api/payments', methods=['POST'])
def payments():
    data = request.json
    phone = data.get('phone')
    if not phone:
        return jsonify({'status': 'error', 'message': 'Phone number not provided'}), 400

    print(f"Received payment for phone number: {phone}")

    # Here you could add code to save the payment to the database
    # For now, we just return a success message

    return jsonify({'status': 'success', 'message': f'Payment for {phone} processed'})

if __name__ == '__main__':
    port = int(os.environ.get('PORT', 5000))
    app.run(host='0.0.0.0', port=port)
