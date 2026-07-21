document.addEventListener('DOMContentLoaded', function () {
  document.querySelectorAll('[data-return-url-link]').forEach(function (link) {
    var url = new URL(link.getAttribute('href'), window.location.origin);
    url.searchParams.set('returnUrl', window.location.pathname + window.location.search);
    link.setAttribute('href', url.pathname + url.search);
  });

  setTimeout(function () {
    document.querySelectorAll('.splash-screen').forEach(function (el) {
      el.remove();
    });
    document.querySelectorAll('.login-form-section,.register-form-section').forEach(function (el) {
      el.classList.remove('auth-form-section-hidden');
      el.classList.add('auth-form-section-visible');
    });
  }, 2000);
});
