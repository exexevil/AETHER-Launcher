(() => {
  'use strict';

  const prefersReducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  // 1. Sticky Navbar & Mobile Menu
  const navbar = document.getElementById('navbar');
  const navToggle = document.getElementById('navToggle');
  const mobileNav = document.getElementById('mobileNav');

  const updateNavbarScroll = () => {
    if (!navbar) return;
    navbar.classList.toggle('is-scrolled', window.scrollY > 18);
  };
  updateNavbarScroll();
  window.addEventListener('scroll', updateNavbarScroll, { passive: true });

  const setMobileNavOpen = (isOpen) => {
    if (!navToggle || !mobileNav) return;
    navToggle.setAttribute('aria-expanded', String(isOpen));
    mobileNav.hidden = !isOpen;
  };

  if (navToggle && mobileNav) {
    navToggle.addEventListener('click', () => {
      const expanded = navToggle.getAttribute('aria-expanded') === 'true';
      setMobileNavOpen(!expanded);
    });

    mobileNav.querySelectorAll('a').forEach((link) => {
      link.addEventListener('click', () => setMobileNavOpen(false));
    });
  }

  // 2. Active Section Highlighting
  const navLinks = Array.from(document.querySelectorAll('.nav-link[data-section]'));
  const trackedSections = ['home', 'features', 'screenshots', 'customization', 'download']
    .map((id) => document.getElementById(id))
    .filter(Boolean);

  if ('IntersectionObserver' in window && trackedSections.length > 0) {
    const navObserver = new IntersectionObserver(
      (entries) => {
        const visible = entries
          .filter((entry) => entry.isIntersecting)
          .sort((a, b) => b.intersectionRatio - a.intersectionRatio)[0];
        if (!visible) return;
        const activeId = visible.target.id;
        navLinks.forEach((link) => {
          link.classList.toggle('is-active', link.dataset.section === activeId);
        });
      },
      { rootMargin: '-35% 0px -45% 0px', threshold: [0.1, 0.35, 0.6] }
    );
    trackedSections.forEach((section) => navObserver.observe(section));
  }

  // 3. Scroll Reveal Animations
  const revealNodes = Array.from(document.querySelectorAll('.reveal'));
  if (prefersReducedMotion || !('IntersectionObserver' in window)) {
    revealNodes.forEach((el) => el.classList.add('is-visible'));
  } else {
    const revealObserver = new IntersectionObserver(
      (entries, observer) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add('is-visible');
            observer.unobserve(entry.target);
          }
        });
      },
      { threshold: 0.12, rootMargin: '0px 0px -40px 0px' }
    );
    revealNodes.forEach((el) => revealObserver.observe(el));
  }

  // 4. Subtle Hero Parallax Tilt (pointer devices only, reduced-motion aware)
  const heroStage = document.querySelector('[data-parallax]');
  if (heroStage && !prefersReducedMotion && window.matchMedia('(pointer: fine)').matches) {
    heroStage.addEventListener('mousemove', (event) => {
      const rect = heroStage.getBoundingClientRect();
      const nx = (event.clientX - rect.left) / rect.width - 0.5;
      const ny = (event.clientY - rect.top) / rect.height - 0.5;
      const rotateY = (nx * 8).toFixed(2);
      const rotateX = (-ny * 6).toFixed(2);
      heroStage.style.transform = `perspective(1100px) rotateX(${rotateX}deg) rotateY(${rotateY}deg)`;
    });

    heroStage.addEventListener('mouseleave', () => {
      heroStage.style.transform = 'perspective(1100px) rotateX(0deg) rotateY(0deg)';
    });
  }

  // 5. Screenshot Gallery Carousel
  const galleryViewport = document.getElementById('galleryViewport');
  const galleryCards = Array.from(document.querySelectorAll('.gallery-card'));
  const carouselTabs = Array.from(document.querySelectorAll('.carousel-tab'));
  const carouselPrev = document.getElementById('carouselPrev');
  const carouselNext = document.getElementById('carouselNext');
  let activeSlide = 0;

  const setActiveSlide = (index, shouldScroll = true) => {
    if (galleryCards.length === 0) return;
    activeSlide = (index + galleryCards.length) % galleryCards.length;

    galleryCards.forEach((card, i) => {
      card.classList.toggle('is-active', i === activeSlide);
    });
    carouselTabs.forEach((tab, i) => {
      const selected = i === activeSlide;
      tab.classList.toggle('is-active', selected);
      tab.setAttribute('aria-selected', String(selected));
    });

    if (shouldScroll && galleryViewport) {
      const targetCard = galleryCards[activeSlide];
      const leftPos = targetCard.offsetLeft - 8;
      galleryViewport.scrollTo({
        left: Math.max(0, leftPos),
        behavior: prefersReducedMotion ? 'auto' : 'smooth',
      });
    }
  };

  carouselTabs.forEach((tab) => {
    tab.addEventListener('click', () => {
      const idx = Number(tab.dataset.slide || 0);
      setActiveSlide(idx, true);
    });
  });

  if (carouselPrev) {
    carouselPrev.addEventListener('click', () => setActiveSlide(activeSlide - 1, true));
  }
  if (carouselNext) {
    carouselNext.addEventListener('click', () => setActiveSlide(activeSlide + 1, true));
  }

  if (galleryViewport) {
    let scrollTimeout = null;
    galleryViewport.addEventListener(
      'scroll',
      () => {
        window.clearTimeout(scrollTimeout);
        scrollTimeout = window.setTimeout(() => {
          const centerX = galleryViewport.scrollLeft + galleryViewport.clientWidth / 2;
          let closestIdx = 0;
          let closestDist = Infinity;
          galleryCards.forEach((card, idx) => {
            const cardCenter = card.offsetLeft + card.offsetWidth / 2;
            const dist = Math.abs(cardCenter - centerX);
            if (dist < closestDist) {
              closestDist = dist;
              closestIdx = idx;
            }
          });
          setActiveSlide(closestIdx, false);
        }, 90);
      },
      { passive: true }
    );
  }

  // 6. Screenshot Lightbox Preview Modal
  const lightbox = document.getElementById('lightbox');
  const lightboxBackdrop = document.getElementById('lightboxBackdrop');
  const lightboxClose = document.getElementById('lightboxClose');
  const lightboxPrev = document.getElementById('lightboxPrev');
  const lightboxNext = document.getElementById('lightboxNext');
  const lightboxImage = document.getElementById('lightboxImage');
  const lightboxTitle = document.getElementById('lightboxTitle');
  const lightboxDesc = document.getElementById('lightboxDesc');

  const triggers = Array.from(document.querySelectorAll('[data-lightbox-src]'));
  let currentLightboxIdx = 0;
  let lastFocusedTrigger = null;

  const renderLightboxSlide = (index) => {
    if (triggers.length === 0 || !lightboxImage || !lightboxTitle || !lightboxDesc) return;
    currentLightboxIdx = (index + triggers.length) % triggers.length;
    const item = triggers[currentLightboxIdx];
    const src = item.getAttribute('data-lightbox-src') || '';
    const title = item.getAttribute('data-lightbox-title') || 'Preview';
    const desc = item.getAttribute('data-lightbox-desc') || '';
    lightboxImage.src = src;
    lightboxImage.alt = title;
    lightboxTitle.textContent = title;
    lightboxDesc.textContent = desc;
  };

  const openLightbox = (index, triggerEl) => {
    if (!lightbox) return;
    lastFocusedTrigger = triggerEl || document.activeElement;
    renderLightboxSlide(index);
    lightbox.hidden = false;
    document.body.style.overflow = 'hidden';
    if (lightboxClose) lightboxClose.focus();
  };

  const closeLightbox = () => {
    if (!lightbox || lightbox.hidden) return;
    lightbox.hidden = true;
    document.body.style.overflow = '';
    if (lastFocusedTrigger && typeof lastFocusedTrigger.focus === 'function') {
      lastFocusedTrigger.focus();
    }
  };

  triggers.forEach((btn, idx) => {
    btn.addEventListener('click', () => openLightbox(idx, btn));
  });

  if (lightboxClose) lightboxClose.addEventListener('click', closeLightbox);
  if (lightboxBackdrop) lightboxBackdrop.addEventListener('click', closeLightbox);
  if (lightboxPrev) lightboxPrev.addEventListener('click', () => renderLightboxSlide(currentLightboxIdx - 1));
  if (lightboxNext) lightboxNext.addEventListener('click', () => renderLightboxSlide(currentLightboxIdx + 1));

  document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape') {
      setMobileNavOpen(false);
      closeLightbox();
    }
    if (lightbox && !lightbox.hidden) {
      if (event.key === 'ArrowLeft') renderLightboxSlide(currentLightboxIdx - 1);
      if (event.key === 'ArrowRight') renderLightboxSlide(currentLightboxIdx + 1);
    }
  });

  // 7. Interactive Personalization Showcase Controls
  const themePanel = document.getElementById('themeDemoPanel');
  const activeThemeLabel = document.getElementById('activeThemeLabel');
  const swatchButtons = Array.from(document.querySelectorAll('.swatch-btn'));

  swatchButtons.forEach((btn) => {
    btn.addEventListener('click', () => {
      const name = btn.getAttribute('data-theme-name') || 'Obsidian Glass';
      const accent = btn.getAttribute('data-accent') || '#38BDF8';
      const surface = btn.getAttribute('data-surface') || 'rgba(16,19,28,0.86)';

      swatchButtons.forEach((b) => b.classList.remove('is-active'));
      btn.classList.add('is-active');

      if (activeThemeLabel) {
        activeThemeLabel.textContent = name;
        activeThemeLabel.style.color = accent;
      }
      if (themePanel) {
        themePanel.style.background = surface;
        themePanel.style.borderColor = `${accent}66`;
      }
    });
  });

  const vSpaceRange = document.getElementById('vSpaceRange');
  const colsRange = document.getElementById('colsRange');
  const vSpaceVal = document.getElementById('vSpaceVal');
  const colsVal = document.getElementById('colsVal');
  const spacingReadout = document.getElementById('spacingReadout');
  const spacingPreviewGrid = document.getElementById('spacingPreviewGrid');

  const syncSpacingPreview = () => {
    if (!vSpaceRange || !colsRange || !spacingPreviewGrid) return;
    const vSpace = Number(vSpaceRange.value);
    const cols = Number(colsRange.value);
    if (vSpaceVal) vSpaceVal.textContent = String(vSpace);
    if (colsVal) colsVal.textContent = String(cols);
    if (spacingReadout) spacingReadout.textContent = `V:${vSpace}dp • ${cols} cols`;
    spacingPreviewGrid.style.setProperty('--preview-gap', `${vSpace}px`);
    spacingPreviewGrid.style.setProperty('--preview-cols', String(cols));
  };

  if (vSpaceRange) vSpaceRange.addEventListener('input', syncSpacingPreview);
  if (colsRange) colsRange.addEventListener('input', syncSpacingPreview);
})();
