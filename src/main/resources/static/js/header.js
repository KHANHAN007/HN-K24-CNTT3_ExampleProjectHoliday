document.addEventListener('DOMContentLoaded', function () {
  var header = document.querySelector('.app-header');
  if (!header) return;

  var isHome = window.location.pathname === '/';
  var isAuth = window.location.pathname === '/login' || window.location.pathname === '/register';
  if (!isHome && !isAuth) {
    header.classList.add('reduced-opacity');
  }

  function handleScroll() {
    if (window.scrollY > 50 || (!isHome && !isAuth)) {
      header.classList.add('scrolled');
    } else {
      header.classList.remove('scrolled');
    }
  }

  handleScroll();
  window.addEventListener('scroll', handleScroll);
});
