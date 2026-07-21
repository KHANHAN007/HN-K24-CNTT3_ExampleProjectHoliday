document.addEventListener('DOMContentLoaded', function () {
  const body = document.body;
  const sidebarToggle = document.querySelector('[data-admin-sidebar-toggle]');
  const sidebarClosers = document.querySelectorAll('[data-admin-sidebar-close]');

  if (sidebarToggle) {
    sidebarToggle.addEventListener('click', function () {
      body.classList.add('admin-sidebar-open');
    });
  }

  sidebarClosers.forEach(function (button) {
    button.addEventListener('click', function () {
      body.classList.remove('admin-sidebar-open');
    });
  });

  bindAdminConfirmForms();

  document.querySelectorAll('[data-print-page]').forEach(function (button) {
    button.addEventListener('click', function () {
      window.print();
    });
  });

  bindAdminImagePreview('posterUrl');
  bindAdminImagePreview('bannerUrl');
  bindAdminImagePreview('imageUrl');
  bindAdminFilePreview('imageFile');
  bindAdminFilePreview('posterFile');
  bindAdminFilePreview('bannerFile');
  bindAdminFilePreview('logoFile');
  bindAdminFilePreview('newsImage');
  bindAdminFilePreview('promotionImage');
  bindBannerTypeFields();
  bindAdminCheckTags();
  bindShowtimeScreenCapacity();
  bindShowtimeScreenFilter();
});

function bindAdminImagePreview(fieldName) {
  const input = document.querySelector('[name="' + fieldName + '"]');
  if (!input) return;

  const preview = document.querySelector('[data-admin-preview="' + fieldName + '"]');
  if (!preview) return;

  const updatePreview = function () {
    const value = input.value && input.value.trim();
    if (!value) {
      preview.removeAttribute('src');
      preview.classList.add('d-none');
      return;
    }
    preview.src = value;
    preview.classList.remove('d-none');
  };

  input.addEventListener('input', updatePreview);
  updatePreview();
}

function bindBannerTypeFields() {
  document.querySelectorAll('[data-banner-type-select]').forEach(function (select) {
    const form = select.closest('form') || document;
    const movieFields = form.querySelectorAll('[data-banner-field="movie"]');
    const eventFields = form.querySelectorAll('[data-banner-field="event"]');
    const movieSelect = form.querySelector('[data-banner-movie-select]');
    const moviePreview = form.querySelector('[data-banner-movie-preview]');

    const updateMoviePreview = function () {
      if (!movieSelect || !moviePreview) return;
      const selectedOption = movieSelect.selectedOptions && movieSelect.selectedOptions[0];
      const imageUrl = selectedOption ? selectedOption.dataset.imageUrl : '';
      if (!imageUrl) {
        moviePreview.removeAttribute('src');
        moviePreview.classList.add('d-none');
        return;
      }
      moviePreview.src = imageUrl;
      moviePreview.classList.remove('d-none');
    };

    const toggleFields = function () {
      const isMovie = select.value === 'movie';

      movieFields.forEach(function (field) {
        field.classList.toggle('d-none', !isMovie);
      });

      eventFields.forEach(function (field) {
        field.classList.toggle('d-none', isMovie);
      });

      updateMoviePreview();
    };

    select.addEventListener('change', toggleFields);
    if (movieSelect) {
      movieSelect.addEventListener('change', updateMoviePreview);
    }
    toggleFields();
  });
}

function bindAdminFilePreview(fieldName) {
  document.querySelectorAll('[data-admin-file-preview-input="' + fieldName + '"]').forEach(function (input) {
    const form = input.closest('form') || document;
    const preview = form.querySelector('[data-admin-file-preview="' + fieldName + '"]');
    if (!preview) return;

    input.addEventListener('change', function () {
      const file = input.files && input.files[0];
      if (!file) return;
      preview.src = URL.createObjectURL(file);
      preview.classList.remove('d-none');
    });
  });
}

function bindAdminCheckTags() {
  document.querySelectorAll('.admin-check-tag input[type="checkbox"]').forEach(function (input) {
    const label = input.closest('.admin-check-tag');
    if (!label) return;

    const sync = function () {
      label.classList.toggle('is-selected', input.checked);
    };

    input.addEventListener('change', sync);
    sync();
  });
}

function bindShowtimeScreenCapacity() {
  document.querySelectorAll('[data-showtime-screen-select]').forEach(function (select) {
    const form = select.closest('form');
    if (!form) return;

    const totalSeatsInput = form.querySelector('[name="totalSeats"]');
    const availableSeatsInput = form.querySelector('[name="availableSeats"]');
    if (!totalSeatsInput || !availableSeatsInput) return;

    const fillSeatsFromSelectedScreen = function () {
      const selectedOption = select.selectedOptions && select.selectedOptions[0];
      const totalSeats = selectedOption ? selectedOption.dataset.totalSeats : '';
      if (!totalSeats) return;

      const currentAvailable = availableSeatsInput.value ? availableSeatsInput.value.trim() : '';
      const currentTotal = totalSeatsInput.value ? totalSeatsInput.value.trim() : '';

      totalSeatsInput.value = totalSeats;
      if (!currentAvailable || currentAvailable === currentTotal) {
        availableSeatsInput.value = totalSeats;
      }
    };

    select.addEventListener('change', fillSeatsFromSelectedScreen);
    fillSeatsFromSelectedScreen();
  });
}

function bindShowtimeScreenFilter() {
  document.querySelectorAll('[data-showtime-theater-select]').forEach(function (theaterSelect) {
    const form = theaterSelect.closest('form');
    const screenSelect = form ? form.querySelector('[data-showtime-screen-select]') : null;
    if (!screenSelect) return;

    const updateScreenOptions = function () {
      const selectedTheaterId = theaterSelect.value;
      let resetSelection = false;

      screenSelect.querySelectorAll('option').forEach(function (option) {
        if (!option.value) {
          option.disabled = false;
          return;
        }
        const screenStatus = (option.dataset.status || 'active').toLowerCase();
        const matchesTheater = !selectedTheaterId || option.dataset.theaterId === selectedTheaterId;
        const shouldEnable = screenStatus === 'active' && matchesTheater;
        option.disabled = !shouldEnable;
        if (option.selected && option.disabled) {
          resetSelection = true;
        }
      });

      if (resetSelection) {
        screenSelect.value = '';
        screenSelect.dispatchEvent(new Event('change'));
      }
    };

    theaterSelect.addEventListener('change', updateScreenOptions);
    updateScreenOptions();
  });
}

function bindAdminConfirmForms() {
  const confirmModal = ensureAdminConfirmModal();
  if (!confirmModal) return;

  const messageElement = confirmModal.querySelector('[data-admin-confirm-message]');
  const confirmButton = confirmModal.querySelector('[data-admin-confirm-accept]');
  let pendingForm = null;

  document.addEventListener('submit', function (event) {
    const form = event.target.closest ? event.target.closest('form[data-confirm]') : null;
    if (!form) return;
    if (form.dataset.confirmed === 'true') {
      delete form.dataset.confirmed;
      return;
    }

    event.preventDefault();
    pendingForm = form;
    messageElement.textContent = form.dataset.confirm || 'Bạn có chắc muốn thực hiện thao tác này?';

    if (window.bootstrap && bootstrap.Modal) {
      bootstrap.Modal.getOrCreateInstance(confirmModal, {
        backdrop: true,
        keyboard: true
      }).show();
      return;
    }

    confirmModal.classList.add('show');
    confirmModal.style.display = 'block';
    confirmModal.removeAttribute('aria-hidden');
    document.body.classList.add('modal-open');
    ensureAdminConfirmBackdrop();
  });

  confirmModal.querySelectorAll('[data-admin-confirm-dismiss]').forEach(function (button) {
    button.addEventListener('click', function () {
      pendingForm = null;
      hideAdminConfirmFallback(confirmModal);
    });
  });

  confirmModal.addEventListener('click', function (event) {
    if (event.target === confirmModal && !(window.bootstrap && bootstrap.Modal)) {
      pendingForm = null;
      hideAdminConfirmFallback(confirmModal);
    }
  });

  confirmButton.addEventListener('click', function () {
    if (!pendingForm) return;
    const form = pendingForm;
    pendingForm = null;
    form.dataset.confirmed = 'true';
    if (window.bootstrap && bootstrap.Modal) {
      bootstrap.Modal.getOrCreateInstance(confirmModal).hide();
    } else {
      hideAdminConfirmFallback(confirmModal);
    }
    HTMLFormElement.prototype.submit.call(form);
  });
}

function ensureAdminConfirmModal() {
  let modal = document.getElementById('adminConfirmModal');
  if (modal) return modal;

  modal = document.createElement('div');
  modal.className = 'modal fade admin-confirm-modal';
  modal.id = 'adminConfirmModal';
  modal.tabIndex = -1;
  modal.setAttribute('aria-hidden', 'true');
  modal.innerHTML =
    '<div class="modal-dialog modal-dialog-centered">' +
      '<div class="modal-content">' +
        '<div class="modal-body">' +
          '<div class="admin-confirm-icon">!</div>' +
          '<h5>Xác nhận thao tác</h5>' +
          '<p data-admin-confirm-message>Bạn có chắc muốn thực hiện thao tác này?</p>' +
        '</div>' +
        '<div class="modal-footer">' +
          '<button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal" data-admin-confirm-dismiss>Hủy</button>' +
          '<button type="button" class="btn btn-danger" data-admin-confirm-accept>Xác nhận</button>' +
        '</div>' +
      '</div>' +
    '</div>';
  document.body.appendChild(modal);
  return modal;
}

function ensureAdminConfirmBackdrop() {
  if (document.querySelector('.admin-confirm-backdrop')) return;
  const backdrop = document.createElement('div');
  backdrop.className = 'modal-backdrop fade show admin-confirm-backdrop';
  backdrop.addEventListener('click', function () {
    const modal = document.getElementById('adminConfirmModal');
    if (modal) hideAdminConfirmFallback(modal);
  });
  document.body.appendChild(backdrop);
}

function hideAdminConfirmFallback(modal) {
  modal.classList.remove('show');
  modal.style.display = 'none';
  modal.setAttribute('aria-hidden', 'true');
  document.body.classList.remove('modal-open');
  document.querySelectorAll('.admin-confirm-backdrop').forEach(function (backdrop) {
    backdrop.remove();
  });
}
