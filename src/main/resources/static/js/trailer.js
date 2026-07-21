document.addEventListener('DOMContentLoaded', function () {
  const modalElement = document.getElementById('trailerModal');
  const iframe = document.getElementById('trailerFrame');
  if (!modalElement || !iframe) return;

  document.addEventListener('click', function (event) {
    const button = event.target.closest('[data-trailer-button]');
    if (!button) return;

    event.preventDefault();
    const embedUrl = toYouTubeEmbedUrl(button.dataset.trailerUrl || '');
    if (!embedUrl) return;

    iframe.src = embedUrl;
    showTrailerModal(modalElement);
  });

  modalElement.addEventListener('hidden.bs.modal', function () {
    iframe.removeAttribute('src');
  });

  modalElement.addEventListener('click', function (event) {
    if (event.target === modalElement) {
      hideTrailerModal(modalElement, iframe);
      iframe.removeAttribute('src');
    }
  });

  modalElement.querySelectorAll('[data-trailer-close], [data-bs-dismiss="modal"]').forEach(function (button) {
    button.addEventListener('click', function (event) {
      event.preventDefault();
      hideTrailerModal(modalElement, iframe);
    });
  });

  document.addEventListener('keydown', function (event) {
    if (event.key === 'Escape' && modalElement.classList.contains('show')) {
      hideTrailerModal(modalElement, iframe);
    }
  });
});

function showTrailerModal(modalElement) {
  if (window.bootstrap && bootstrap.Modal) {
    bootstrap.Modal.getOrCreateInstance(modalElement, {
      backdrop: true,
      keyboard: true
    }).show();
    return;
  }

  modalElement.classList.add('show');
  modalElement.style.display = 'block';
  modalElement.removeAttribute('aria-hidden');
  document.body.classList.add('modal-open');
}

function hideTrailerModal(modalElement, iframe) {
  if (iframe) {
    iframe.removeAttribute('src');
  }

  if (window.bootstrap && bootstrap.Modal) {
    bootstrap.Modal.getOrCreateInstance(modalElement).hide();
    cleanupModalShell(modalElement);
    return;
  }

  cleanupModalShell(modalElement);
}

function cleanupModalShell(modalElement) {
  modalElement.classList.remove('show');
  modalElement.style.display = 'none';
  modalElement.setAttribute('aria-hidden', 'true');
  document.body.classList.remove('modal-open');
  document.body.style.removeProperty('overflow');
  document.body.style.removeProperty('padding-right');
  document.querySelectorAll('.modal-backdrop').forEach(function (backdrop) {
    backdrop.remove();
  });
}

function toYouTubeEmbedUrl(url) {
  if (!url) return '';
  try {
    const parsed = new URL(url);
    let videoId = '';

    if (parsed.hostname.includes('youtu.be')) {
      videoId = parsed.pathname.split('/').filter(Boolean)[0] || '';
    } else if (parsed.pathname.startsWith('/embed/')) {
      videoId = parsed.pathname.split('/').filter(Boolean)[1] || '';
    } else if (parsed.pathname.startsWith('/shorts/')) {
      videoId = parsed.pathname.split('/').filter(Boolean)[1] || '';
    } else {
      videoId = parsed.searchParams.get('v') || '';
    }

    if (!videoId) return '';
    return 'https://www.youtube.com/embed/' + encodeURIComponent(videoId) + '?autoplay=1&rel=0';
  } catch (error) {
    return '';
  }
}
