const { test } = require('node:test');
const assert = require('node:assert/strict');
const vm = require('node:vm');
const fs = require('node:fs');
const path = require('node:path');

function load(filename, response) {
  const alerts = [];
  const requests = [];
  const context = vm.createContext({
    document: { addEventListener() {} },
    fetch: async (url, options) => {
      requests.push({ url, options });
      return response;
    },
    alert: message => alerts.push(message),
  });
  const source = fs.readFileSync(path.join(__dirname, '../../main/resources/static/js', filename), 'utf8');
  vm.runInContext(source, context);
  return { context, alerts, requests };
}

test('시간 선택 예약이 실패하면 이름과 날짜와 선택한 시간을 유지한다', async () => {
  const { context, alerts, requests } = load('new-reservation.js', {
    status: 409, json: async () => ({ message: '이미 예약된 날짜와 시간입니다.' }),
  });
  const fields = {
    'input[type="text"]': { value: '브라운' },
    'input[type="date"]': { value: '2027-01-01' },
    'select': { value: '42' },
  };
  const row = {
    querySelector: selector => fields[selector],
    querySelectorAll: () => [...Object.values(fields), button],
  };
  const button = { disabled: false, parentNode: { parentNode: row } };
  vm.runInContext('isEditing = true', context);
  await context.saveRow({ target: button });
  assert.deepEqual(alerts, ['이미 예약된 날짜와 시간입니다.']);
  assert.equal(vm.runInContext('isEditing', context), true);
  assert.equal(button.disabled, false);
  assert.equal(fields.select.value, '42');
  assert.deepEqual(JSON.parse(requests[0].options.body), {
    name: '브라운', date: '2027-01-01', time: '42',
  });
});

test('시간 등록이 실패하면 입력과 편집 상태를 유지한다', async () => {
  const { context, alerts } = load('time.js', {
    status: 409, json: async () => ({ message: '이미 등록된 시간입니다.' }),
  });
  const inputs = [{ value: '15:40' }];
  const row = { querySelectorAll: selector => selector === 'input' ? inputs : [...inputs, button] };
  const button = { disabled: false, parentNode: { parentNode: row } };
  vm.runInContext('isEditing = true', context);
  await context.saveRow({ target: button });
  assert.deepEqual(alerts, ['이미 등록된 시간입니다.']);
  assert.equal(inputs[0].value, '15:40');
  assert.equal(vm.runInContext('isEditing', context), true);
  assert.equal(button.disabled, false);
});

for (const filename of ['new-reservation.js', 'time.js']) {
  test(`${filename}: 등록 요청 중에는 취소 버튼으로 편집 행을 지울 수 없다`, async () => {
    let completeRequest;
    const response = new Promise(resolve => { completeRequest = resolve; });
    const { context } = load(filename, response);
    const name = { value: '브라운' };
    const date = { value: '2027-01-01' };
    const time = { value: '42' };
    const buttons = [];
    let removed = false;
    const row = {
      insertCell: () => ({ appendChild(button) {
        buttons.push(button);
        button.parentNode = { parentNode: row };
      } }),
      querySelector: selector => ({ 'input[type="text"]': name, 'input[type="date"]': date, select: time })[selector],
      querySelectorAll: selector => selector === 'input' ? [time] : [name, date, time, ...buttons],
      remove() { removed = true; },
    };
    context.document.createElement = () => ({
      disabled: false,
      classList: { add() {} },
      addEventListener(event, listener) { this.listener = listener; },
    });
    context.addSaveAndCancelButtonsToRow(row);
    vm.runInContext('isEditing = true', context);
    const saving = context.saveRow({ target: buttons[0] });
    if (!buttons[1].disabled) buttons[1].listener();
    const removedDuringSave = removed;
    completeRequest({ status: 400, json: async () => ({ message: '입력값을 확인해 주세요.' }) });
    await saving;
    assert.equal(removedDuringSave, false);
    assert.equal(buttons[1].disabled, false);
    assert.equal(vm.runInContext('isEditing', context), true);
  });

  test(`${filename}: 삭제 실패 시 행을 남기고 오류를 안내한다`, async () => {
    const { context, alerts } = load(filename, {
      status: 409, json: async () => ({ message: '삭제할 수 없습니다.' }),
    });
    let removed = false;
    const row = { cells: [{ textContent: '42' }], remove() { removed = true; } };
    await context.deleteRow({ target: { closest: () => row } });
    assert.equal(removed, false);
    assert.deepEqual(alerts, ['삭제할 수 없습니다.']);
  });

  test(`${filename}: JSON이 없는 오류에도 기본 안내를 제공한다`, async () => {
    const { context } = load(filename, {
      status: 500, json: async () => { throw new Error('not json'); },
    });
    await assert.rejects(context.requestRead(), /잠시 후 다시 시도/);
  });
}
