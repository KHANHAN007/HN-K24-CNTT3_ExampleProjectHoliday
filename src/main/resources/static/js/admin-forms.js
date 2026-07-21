document.addEventListener('DOMContentLoaded', function () {
  bindReusableEditModals();
  reopenServerValidationModal();
});

function bindReusableEditModals() {
  document.querySelectorAll('.modal').forEach(function (modalElement) {
    const form = modalElement.querySelector('form[data-admin-edit-form]');
    if (!form) return;

    modalElement.addEventListener('show.bs.modal', function (event) {
      const button = event.relatedTarget;
      if (!button || !button.matches('[data-admin-edit-target]')) return;

      if (button.dataset.action) {
        form.action = button.dataset.action;
      }

      fillFormFromButtonData(form, button);
      clearValidationState(form);
    });
  });
}

function reopenServerValidationModal() {
  if (!window.ADMIN_OPEN_MODAL || !window.bootstrap) return;

  const modalElement = document.getElementById(window.ADMIN_OPEN_MODAL);
  if (!modalElement) return;

  bootstrap.Modal.getOrCreateInstance(modalElement).show();
}

function fillFormFromButtonData(form, button) {
  Array.from(button.attributes).forEach(function (attribute) {
    if (!attribute.name.startsWith('data-field-')) return;

    const fieldName = toCamelCase(attribute.name.substring('data-field-'.length));
    const field = form.elements[fieldName];
    if (!field) return;

    if (typeof RadioNodeList !== 'undefined' && field instanceof RadioNodeList) {
      Array.from(field).forEach(function (input) {
        input.checked = input.value === attribute.value;
      });
      return;
    }

    if (field.multiple) {
      const values = parseMultiValue(attribute.value);
      Array.from(field.options || []).forEach(function (option) {
        option.selected = values.includes(option.value);
      });
      return;
    }

    field.value = attribute.value || '';
  });
}

function toCamelCase(value) {
  return value.replace(/-([a-z])/g, function (_, letter) {
    return letter.toUpperCase();
  });
}

function parseMultiValue(value) {
  return (value || '')
    .replace('[', '')
    .replace(']', '')
    .split(',')
    .map(function (item) {
      return item.trim();
    })
    .filter(Boolean);
}

function clearValidationState(form) {
  form.querySelectorAll('.is-invalid').forEach(function (element) {
    element.classList.remove('is-invalid');
  });
  form.querySelectorAll('.invalid-feedback').forEach(function (element) {
    element.textContent = '';
  });
  form.querySelectorAll('.alert-danger').forEach(function (element) {
    element.remove();
  });
}
