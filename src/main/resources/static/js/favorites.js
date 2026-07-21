document.addEventListener('DOMContentLoaded', function () {
  document.querySelectorAll('[data-favorite-form]').forEach(function (form) {
    form.addEventListener('submit', function (event) {
      if (!window.fetch) return;

      event.preventDefault();
      const button = form.querySelector('.favorite-button, .favorite-detail-button');
      if (button) {
        button.disabled = true;
      }

      const formData = new FormData(form);
      fetch(form.action.replace(/\/toggle$/, '/toggle.json'), {
        method: 'POST',
        body: formData,
        credentials: 'same-origin',
        headers: {
          'X-Requested-With': 'XMLHttpRequest'
        }
      })
        .then(function (response) {
          if (response.redirected) {
            window.location.href = response.url;
            return null;
          }
          if (response.status === 401 || response.status === 403) {
            window.location.href = '/login?returnUrl=' + encodeURIComponent(window.location.pathname + window.location.search);
            return null;
          }
          if (!response.ok) {
            throw new Error('Favorite request failed');
          }
          return response.json();
        })
        .then(function (data) {
          if (!data || !button) return;
          button.classList.toggle('favorite-active', Boolean(data.favorite));
          button.textContent = button.classList.contains('favorite-detail-button') ? data.detailLabel : data.label;
          button.title = data.title;
        })
        .catch(function () {
          form.submit();
        })
        .finally(function () {
          if (button) {
            button.disabled = false;
          }
        });
    });
  });
});
