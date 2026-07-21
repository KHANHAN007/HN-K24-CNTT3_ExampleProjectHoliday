document.addEventListener("DOMContentLoaded", function () {
    const heroSection = document.querySelector(".hero-section");
    if (!heroSection) {
        return;
    }

    const slides = Array.from(heroSection.querySelectorAll(".hero-slide"));
    const thumbnails = Array.from(heroSection.querySelectorAll(".thumbnail-item"));

    if (slides.length <= 1) {
        return;
    }

    let activeIndex = slides.findIndex((slide) => slide.classList.contains("active"));
    let autoplayId = null;

    if (activeIndex < 0) {
        activeIndex = 0;
    }

    function clearBootstrapTransitionClasses(element) {
        element.classList.remove(
            "carousel-item-start",
            "carousel-item-end",
            "carousel-item-next",
            "carousel-item-prev"
        );
    }

    function showSlide(index) {
        activeIndex = (index + slides.length) % slides.length;

        slides.forEach((slide, slideIndex) => {
            clearBootstrapTransitionClasses(slide);
            slide.classList.toggle("active", slideIndex === activeIndex);
        });

        thumbnails.forEach((thumbnail, thumbnailIndex) => {
            thumbnail.classList.toggle("active", thumbnailIndex === activeIndex);
            thumbnail.setAttribute("aria-selected", String(thumbnailIndex === activeIndex));
        });
    }

    function stopAutoplay() {
        if (autoplayId) {
            window.clearInterval(autoplayId);
            autoplayId = null;
        }
    }

    function startAutoplay() {
        stopAutoplay();
        autoplayId = window.setInterval(function () {
            showSlide(activeIndex + 1);
        }, 5000);
    }

    thumbnails.forEach((thumbnail, index) => {
        thumbnail.setAttribute("role", "button");
        thumbnail.setAttribute("tabindex", "0");
        thumbnail.setAttribute("aria-label", "Chuyển đến banner " + (index + 1));

        thumbnail.addEventListener("click", function () {
            showSlide(index);
            startAutoplay();
        });

        thumbnail.addEventListener("keydown", function (event) {
            if (event.key === "Enter" || event.key === " ") {
                event.preventDefault();
                showSlide(index);
                startAutoplay();
            }
        });
    });

    heroSection.addEventListener("mouseenter", stopAutoplay);
    heroSection.addEventListener("mouseleave", startAutoplay);

    document.addEventListener("visibilitychange", function () {
        if (document.hidden) {
            stopAutoplay();
        } else {
            startAutoplay();
        }
    });

    showSlide(activeIndex);
    startAutoplay();
});
