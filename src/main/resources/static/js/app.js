/* ==========================================================================
   APP.JS - perilaku sisi browser untuk halaman Thymeleaf
   Letakkan di: src/main/resources/static/js/app.js
   Tidak memanggil backend; seluruh pengiriman data memakai <form> biasa.
   ========================================================================== */
(function () {
  'use strict';

  /* ---------- Toast ---------- */
  function tampilkanToast(pesan, jenis) {
    var kotak = document.createElement('div');
    kotak.className = 'toast-box ' + (jenis || '');
    kotak.textContent = pesan;
    document.body.appendChild(kotak);
    requestAnimationFrame(function () { kotak.classList.add('show'); });
    setTimeout(function () {
      kotak.classList.remove('show');
      setTimeout(function () { kotak.remove(); }, 300);
    }, 2600);
  }

  // Ubah pesan flash dari Spring menjadi popup, bukan banner di halaman.
  document.querySelectorAll('[data-toast-message]').forEach(function (pesan) {
    tampilkanToast(
      pesan.getAttribute('data-toast-text') || '',
      pesan.getAttribute('data-toast-message') === 'danger' ? 'danger' : ''
    );
  });

  /* ---------- Jam WITA: <span data-jam="pendek|panjang"> ---------- */
  function formatJam(mode) {
    var sekarang = new Date();
    var zona = 'Asia/Makassar';
    var jam = sekarang.toLocaleTimeString('id-ID', { hour: '2-digit', minute: '2-digit', hour12: false, timeZone: zona }).replace(':', '.');
    if (mode === 'panjang') {
      var tanggalPanjang = sekarang.toLocaleDateString('id-ID', { weekday: 'long', day: '2-digit', month: 'long', year: 'numeric', timeZone: zona });
      return tanggalPanjang + ', ' + jam.replace('.', ':') + ' WITA';
    }
    var tanggal = sekarang.toLocaleDateString('id-ID', { day: '2-digit', month: 'long', year: 'numeric', timeZone: zona });
    return jam + ' WITA ' + tanggal;
  }
  function perbaruiJam() {
    document.querySelectorAll('[data-jam]').forEach(function (el) {
      el.textContent = formatJam(el.getAttribute('data-jam'));
    });
  }
  perbaruiJam();
  setInterval(perbaruiJam, 30000);

  /* ---------- Pencarian cepat di halaman: <input data-search-target="selector"> ---------- */
  document.querySelectorAll('[data-search-target]').forEach(function (input) {
    input.addEventListener('input', function () {
      var kata = input.value.trim().toLowerCase();
      document.querySelectorAll(input.getAttribute('data-search-target')).forEach(function (el) {
        el.style.display = el.textContent.toLowerCase().indexOf(kata) > -1 ? '' : 'none';
      });
    });
  });

  /* ---------- Pencarian langsung ke server: <form data-live-search> ----------
     Mengetik di kolom cari otomatis mengirim form (tanpa Enter) setelah jeda singkat.
     Setelah halaman dimuat ulang, kursor dikembalikan ke akhir teks. */
  document.querySelectorAll('form[data-live-search]').forEach(function (form) {
    var input = form.querySelector('input[name="q"]');
    if (!input) { return; }
    var kunci = 'fokusCari:' + location.pathname;
    var timer = null;

    if (sessionStorage.getItem(kunci)) {
      sessionStorage.removeItem(kunci);
      input.focus();
      var panjang = input.value.length;
      input.setSelectionRange(panjang, panjang);
    }

    var terakhir = input.value;
    input.addEventListener('input', function () {
      clearTimeout(timer);
      timer = setTimeout(function () {
        if (input.value === terakhir) { return; }
        terakhir = input.value;
        sessionStorage.setItem(kunci, '1');
        form.submit();
      }, 350);
    });
  });

  /* ---------- Filter kategori: <select data-filter-category="selector"> ---------- */
  document.querySelectorAll('[data-filter-category]').forEach(function (pilihan) {
    var selektor = pilihan.getAttribute('data-filter-category');
    var baris = document.querySelectorAll(selektor);
    var daftar = [];
    baris.forEach(function (el) {
      var k = el.getAttribute('data-kategori');
      if (k && daftar.indexOf(k) === -1) { daftar.push(k); }
    });
    daftar.sort().forEach(function (k) {
      var opsi = document.createElement('option');
      opsi.value = k;
      opsi.textContent = k;
      pilihan.appendChild(opsi);
    });
    pilihan.addEventListener('change', function () {
      baris.forEach(function (el) {
        el.style.display = (!pilihan.value || el.getAttribute('data-kategori') === pilihan.value) ? '' : 'none';
      });
    });
  });

  /* ---------- Live search katalog: cari otomatis tanpa menekan Enter ---------- */
  document.querySelectorAll('.form-katalog input[name="q"]').forEach(function (input) {
    var timerPencarian;
    input.addEventListener('input', function () {
      var form = input.form;
      if (!form) { return; }
      window.clearTimeout(timerPencarian);
      timerPencarian = window.setTimeout(function () {
        // Kirim pencarian setelah pengguna berhenti mengetik selama 400 ms.
        if (form.requestSubmit) {
          form.requestSubmit();
        } else {
          form.submit();
        }
      }, 400);
    });
  });

  /* ---------- Kirim otomatis form saat pilihan berubah: <select data-auto-submit> ---------- */
  document.querySelectorAll('[data-auto-submit]').forEach(function (el) {
    el.addEventListener('change', function () { if (el.form) { el.form.submit(); } });
  });

  /* ---------- Pratinjau foto: <input type="file" data-pratinjau-foto="#idGambar"> ---------- */
  document.querySelectorAll('[data-pratinjau-foto]').forEach(function (input) {
    input.addEventListener('change', function () {
      var berkas = input.files && input.files[0];
      if (!berkas) { return; }
      if (berkas.size > 2 * 1024 * 1024) {
        tampilkanToast('Ukuran gambar maksimal 2 MB.', 'danger');
        input.value = '';
        return;
      }
      if (berkas.type !== 'image/png' && berkas.type !== 'image/jpeg') {
        tampilkanToast('Format gambar harus JPG atau PNG.', 'danger');
        input.value = '';
        return;
      }
      var gambar = document.querySelector(input.getAttribute('data-pratinjau-foto'));
      if (gambar) { gambar.src = URL.createObjectURL(berkas); }
    });
  });

  /* ---------- Konfirmasi sebelum submit: <form data-konfirmasi="Pesan"> ---------- */
  document.querySelectorAll('form[data-konfirmasi]').forEach(function (form) {
    form.addEventListener('submit', function (e) {
      if (!window.confirm(form.getAttribute('data-konfirmasi'))) { e.preventDefault(); }
    });
  });

  /* ---------- Tombol yang belum punya backend: <... data-belum-aktif> ----------
     Hapus blok ini bila tidak ingin menampilkan pemberitahuan apa pun. */
  document.addEventListener('click', function (e) {
    var tombol = e.target.closest('[data-belum-aktif]');
    if (tombol) {
      e.preventDefault();
      tampilkanToast('Fitur ini belum tersedia.', 'danger');
    }
  });

  /* ---------- Modal: [data-buka-modal="idModal"] dan [data-tutup-modal] ---------- */
  function bukaModal(id, formTarget) {
    var modal = document.getElementById(id);
    if (!modal) { return; }
    if (formTarget) { modal.setAttribute('data-form-target', formTarget); }
    modal.classList.add('active');
  }
  function tutupModal(modal) { modal.classList.remove('active'); }

  document.addEventListener('click', function (e) {
    var pembuka = e.target.closest('[data-buka-modal]');
    if (pembuka) { bukaModal(pembuka.getAttribute('data-buka-modal'), pembuka.getAttribute('data-form')); return; }
    var penutup = e.target.closest('[data-tutup-modal]');
    if (penutup) { tutupModal(penutup.closest('.modal-overlay')); return; }
    if (e.target.classList && e.target.classList.contains('modal-overlay')) { tutupModal(e.target); }
  });
  document.addEventListener('keydown', function (e) {
    if (e.key === 'Escape') {
      document.querySelectorAll('.modal-overlay.active').forEach(tutupModal);
    }
  });

  /* ---------- Pad tanda tangan (modal #modalTandaTangan) ---------- */
  var kanvas = document.getElementById('kanvasTtd');
  if (kanvas) {
    var ctx = kanvas.getContext('2d');
    var menggambar = false;
    var adaGoresan = false;
    var petunjuk = document.getElementById('petunjukTtd');

    function sesuaikanUkuran() {
      var kotak = kanvas.getBoundingClientRect();
      if (kotak.width === 0) { return; }
      kanvas.width = kotak.width;
      kanvas.height = kotak.height;
      ctx.lineWidth = 2.2;
      ctx.lineCap = 'round';
      ctx.strokeStyle = '#0f172a';
      adaGoresan = false;
      if (petunjuk) { petunjuk.style.display = ''; }
    }
    function posisi(e) {
      var kotak = kanvas.getBoundingClientRect();
      var titik = e.touches ? e.touches[0] : e;
      return { x: titik.clientX - kotak.left, y: titik.clientY - kotak.top };
    }
    function mulai(e) {
      e.preventDefault();
      menggambar = true;
      var p = posisi(e);
      ctx.beginPath();
      ctx.moveTo(p.x, p.y);
    }
    function gerak(e) {
      if (!menggambar) { return; }
      e.preventDefault();
      var p = posisi(e);
      ctx.lineTo(p.x, p.y);
      ctx.stroke();
      adaGoresan = true;
      if (petunjuk) { petunjuk.style.display = 'none'; }
    }
    function selesai() { menggambar = false; }

    kanvas.addEventListener('mousedown', mulai);
    kanvas.addEventListener('mousemove', gerak);
    window.addEventListener('mouseup', selesai);
    kanvas.addEventListener('touchstart', mulai, { passive: false });
    kanvas.addEventListener('touchmove', gerak, { passive: false });
    kanvas.addEventListener('touchend', selesai);

    var modalTtd = document.getElementById('modalTandaTangan');
    new MutationObserver(function () {
      if (modalTtd.classList.contains('active')) { sesuaikanUkuran(); }
    }).observe(modalTtd, { attributes: true, attributeFilter: ['class'] });

    document.getElementById('btnBersihkanTtd').addEventListener('click', sesuaikanUkuran);
    document.getElementById('btnKonfirmasiTtd').addEventListener('click', function () {
      if (!adaGoresan) {
        tampilkanToast('Tanda tangan belum diisi.', 'danger');
        return;
      }
      var form = document.getElementById(modalTtd.getAttribute('data-form-target'));
      if (form) { form.submit(); }
    });
  }

  /* ---------- Pilihan peran di halaman sign up: [data-role] ---------- */
  document.querySelectorAll('[data-role]').forEach(function (kartu) {
    kartu.addEventListener('click', function () {
      document.querySelectorAll('[data-role]').forEach(function (k) { k.classList.remove('selected'); });
      kartu.classList.add('selected');
    });
  });

    /* ---------- Pagination sisi browser: <div class="pagination-wrapper" data-per-halaman="10"> ---------- */
  document.querySelectorAll('.pagination-wrapper').forEach(function (wadah) {
    var tabel = wadah.parentElement.querySelector('table');
    if (!tabel) { return; }
    var perHalaman = parseInt(wadah.getAttribute('data-per-halaman') || '10', 10);
    var halaman = 1;

    function buatTombol(teks, tujuan, nonaktif, aktif) {
      var b = document.createElement('button');
      b.type = 'button';
      b.className = 'btn-page-ctrl' + (aktif ? ' active-page' : '');
      b.textContent = teks;
      b.disabled = nonaktif;
      b.addEventListener('click', function () { halaman = tujuan; tampil(); });
      wadah.appendChild(b);
    }

    function tampil() {
      var semua = tabel.querySelectorAll('tbody tr');
      // baris yang disembunyikan oleh pencarian/filter (style.display) tidak dihitung
      var baris = Array.prototype.filter.call(semua, function (tr) { return tr.style.display !== 'none'; });
      var total = Math.max(1, Math.ceil(baris.length / perHalaman));
      if (halaman > total) { halaman = total; }

      semua.forEach(function (tr) { tr.classList.remove('hal-sembunyi'); });
      baris.forEach(function (tr, i) {
        tr.classList.toggle('hal-sembunyi', i < (halaman - 1) * perHalaman || i >= halaman * perHalaman);
      });

      wadah.innerHTML = '';
      wadah.style.display = total > 1 ? '' : 'none';
      buatTombol('<', halaman - 1, halaman === 1, false);
      for (var n = 1; n <= total; n++) { buatTombol(String(n), n, false, n === halaman); }
      buatTombol('>', halaman + 1, halaman === total, false);
    }

    
    document.addEventListener('input', function () { halaman = 1; tampil(); });
    document.addEventListener('change', function () { halaman = 1; tampil(); });
    tampil();
  });
})();
