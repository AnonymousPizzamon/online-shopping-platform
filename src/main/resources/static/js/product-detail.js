document.addEventListener('DOMContentLoaded', function () {
    const mainImage = document.getElementById('mainImage');

    document.querySelectorAll('.thumbnail-img').forEach(function (thumb) {
        thumb.addEventListener('click', function () {
            if (mainImage) {
                mainImage.src = thumb.src;
            }
        });
    });

    document.querySelectorAll('.color-option').forEach(function (btn) {
        btn.addEventListener('click', function () {
            document.querySelectorAll('.color-option').forEach(function (b) {
                b.classList.remove('btn-secondary', 'active');
                b.classList.add('btn-outline-secondary');
            });
            btn.classList.remove('btn-outline-secondary');
            btn.classList.add('btn-secondary', 'active');

            const colorInput = document.getElementById('orderColor');
            if (colorInput) {
                colorInput.value = btn.dataset.color;
            }
        });
    });
});
