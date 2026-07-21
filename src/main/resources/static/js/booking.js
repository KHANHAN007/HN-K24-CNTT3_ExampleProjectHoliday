document.addEventListener('DOMContentLoaded', function () {
  var seatInputs = Array.from(document.querySelectorAll('[data-seat-input]'));
  var selectedList = document.querySelector('[data-selected-seats]');
  var totalEl = document.querySelector('[data-booking-total]');
  var submitButton = document.querySelector('[data-booking-submit]');
  var formatter = new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' });

  function updateSummary() {
    var selected = seatInputs.filter(function (input) { return input.checked; });
    var total = selected.reduce(function (sum, input) {
      return sum + Number(input.dataset.price || 0);
    }, 0);

    seatInputs.forEach(function (input) {
      var seat = input.parentElement ? input.parentElement.querySelector('.seat') : null;
      if (seat) {
        seat.classList.toggle('selected', input.checked);
      }
    });

    if (selectedList) {
      if (selected.length === 0) {
        selectedList.textContent = 'Chưa chọn ghế';
      } else {
        selectedList.textContent = selected.map(function (input) { return input.value; }).join(', ');
      }
    }
    if (totalEl) totalEl.textContent = formatter.format(total);
    if (submitButton) submitButton.disabled = selected.length === 0;
  }

  seatInputs.forEach(function (input) {
    input.addEventListener('change', updateSummary);
  });
  updateSummary();

  document.querySelectorAll('[data-print-page]').forEach(function (button) {
    button.addEventListener('click', function () {
      window.print();
    });
  });
});
