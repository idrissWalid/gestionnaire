let tableBody = document.getElementById("table-body");

function addRow() {
  let row = document.createElement("tr");
  row.innerHTML = `
    <td><input type="text" placeholder="Provenance"></td>
    <td><input type="number" value="0" onchange="updateTotals()"></td>
    <td><input type="text" placeholder="Raison"></td>
    <td><input type="number" value="0" onchange="updateTotals()"></td>
  `;
  tableBody.appendChild(row);
  updateTotals();
}

function updateTotals() {
  let argentTotal = 0;
  let depensesTotal = 0;

  tableBody.querySelectorAll("tr").forEach(row => {
    let argent = parseFloat(row.children[1].children[0].value) || 0;
    let depenses = parseFloat(row.children[3].children[0].value) || 0;
    argentTotal += argent;
    depensesTotal += depenses;
  });

  document.getElementById("total-argent").innerText = "Total : " + argentTotal;
  document.getElementById("total-depenses").innerText = "Total : " + depensesTotal;
}

function saveTable() {
  let rows = [];
  tableBody.querySelectorAll("tr").forEach(row => {
    let provenance = row.children[0].children[0].value || "";
    let argent = parseFloat(row.children[1].children[0].value) || 0;
    let raison = row.children[2].children[0].value || "";
    let depenses = parseFloat(row.children[3].children[0].value) || 0;
    rows.push([provenance, argent, raison, depenses]);
  });

  fetch('/save', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ rows: rows })
  }).then(res => res.json()).then(data => {
    alert('Données sauvegardées !');
  });
}

function loadTable() {
  fetch('/load').then(res => res.json()).then(data => {
    data.rows.forEach(r => {
      addRow();
      let lastRow = tableBody.lastElementChild;
      lastRow.children[0].children[0].value = r[0];
      lastRow.children[1].children[0].value = r[1];
      lastRow.children[2].children[0].value = r[2];
      lastRow.children[3].children[0].value = r[3];
    });
    updateTotals();
  });
}

window.onload = loadTable;
