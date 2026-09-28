document.addEventListener('DOMContentLoaded', function () {
    const container = document.getElementById('colorsContainer');
    const addBtn = document.getElementById('addColorBtn');

    addBtn.addEventListener('click', function () {
        const row = document.createElement('div');
        row.className = 'input-group mb-2';
        row.innerHTML =
            '<input type="text" name="colors" class="form-control" placeholder="e.g. Blue">' +
            '<button type="button" class="btn btn-outline-danger remove-color-btn">Remove</button>';
        container.appendChild(row);
    });

    container.addEventListener('click', function (e) {
        if (e.target.classList.contains('remove-color-btn')) {
            const rows = container.querySelectorAll('.input-group');
            // Always keep at least one row so the form still has a colors input.
            if (rows.length > 1) {
                e.target.closest('.input-group').remove();
            } else {
                e.target.closest('.input-group').querySelector('input').value = '';
            }
        }
    });
});
