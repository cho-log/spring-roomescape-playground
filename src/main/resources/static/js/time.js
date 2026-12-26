let isEditing = false;
const TIME_API_ENDPOINT = '/times';

document.addEventListener('DOMContentLoaded', () => {
  document.getElementById('add-time').addEventListener('click', addEditableRow);
  fetchTimes();
});

function addEditableRow() {

  if (isEditing) return;

  const tableBody = document.getElementById('time-table-body');
  const row = tableBody.insertRow();
  isEditing = true;

  createEditableFieldsFor(row);
  addSaveAndCancelButtonsToRow(row);
}

function createEditableFieldsFor(row) {
  const fields = ['', createInput('time')];
  fields.forEach((field, index) => {
    const cell = row.insertCell(index);
    if (typeof field === 'string') {
      cell.textContent = field;
    } else {
      cell.appendChild(field);
    }
  });
}

function createInput(type) {
  const input = document.createElement('input');
  input.type = type;
  input.className = 'form-control';
  return input;
}

function addSaveAndCancelButtonsToRow(row) {
  const actionCell = row.insertCell(2);
  actionCell.appendChild(createActionButton('확인', 'btn-primary', saveRow));
  actionCell.appendChild(createActionButton('취소', 'btn-secondary', () => {
    row.remove();
    isEditing = false;
  }));
}

function createActionButton(label, className, eventListener) {
  const button = document.createElement('button');
  button.textContent = label;
  button.classList.add('btn', className, 'mr-2');
  button.addEventListener('click', eventListener);
  return button;
}

function saveRow(event) {
  const row = event.target.parentNode.parentNode;
  const inputs = row.querySelectorAll('input');

  const time = {
    time: inputs[0].value,
  };

  const saveButton = event.target;
  if (saveButton.disabled) return;
  const controls = row.querySelectorAll('input, select, button');
  controls.forEach(control => { control.disabled = true; });
  return requestCreate(time)
      .then(data => updateRowWithTimeData(row, data))
      .catch(error => alert(error.message))
      .finally(() => {
        controls.forEach(control => { control.disabled = false; });
      });
}

function updateRowWithTimeData(row, data) {
  const cells = row.cells;
  cells[0].textContent = data.id;
  cells[1].textContent = data.time;

  cells[2].innerHTML = '';
  cells[2].appendChild(createActionButton('삭제', 'btn-danger', deleteRow));

  isEditing = false;

  for (let i = 1; i <= 1; i++) {
    const inputElement = cells[i].querySelector('input');
    if (inputElement) {
      inputElement.remove();
    }
  }
}

function deleteRow(event) {
  const row = event.target.closest('tr');
  const id = row.cells[0].textContent;

  return requestDelete(id)
      .then(() => row.remove())
      .catch(error => alert(error.message));
}

function fetchTimes() {
  return requestRead()
      .then(renderTimes)
      .catch(error => alert(error.message));
}

function renderTimes(data) {
  const tableBody = document.getElementById('time-table-body');
  tableBody.innerHTML = '';

  data.forEach(time => {
    const row = tableBody.insertRow();
    insertTimeRow(row, time);
  });
}

function insertTimeRow(row, time) {
  ['id', 'time'].forEach((field, index) => {
    row.insertCell(index).textContent = time[field];
  });

  const actionCell = row.insertCell(2);
  actionCell.appendChild(createActionButton('삭제', 'btn-danger', deleteRow));
}

function requestCreate(time) {
  const requestOptions = {
    method: 'POST',
    headers: {'Content-Type': 'application/json'},
    body: JSON.stringify(time)
  };

  return fetch(TIME_API_ENDPOINT, requestOptions)
      .then(response => {
        if (response.status === 201) return response.json();
        return rejectResponse(response);
      });
}

function requestRead() {
  return fetch(TIME_API_ENDPOINT)
      .then(response => {
        if (response.status === 200) return response.json();
        return rejectResponse(response);
      });
}

function requestDelete(id) {
  const requestOptions = {
    method: 'DELETE',
  };

  return fetch(`${TIME_API_ENDPOINT}/${id}`, requestOptions)
      .then(response => {
        if (response.status !== 204) return rejectResponse(response);
      });
}

async function rejectResponse(response) {
  let message = '요청을 처리하지 못했습니다. 잠시 후 다시 시도해 주세요.';
  try {
    const error = await response.json();
    if (typeof error.message === 'string' && error.message) {
      message = error.message;
    }
  } catch {
    // JSON 본문이 없는 오류도 기본 안내 메시지로 처리한다.
  }
  throw new Error(message);
}
