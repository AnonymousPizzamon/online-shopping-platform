// My Listings form: add and remove custom field rows.
document.addEventListener('DOMContentLoaded', function () {
    const container = document.getElementById('fieldsContainer');
    const template = document.getElementById('fieldRowTemplate');

    function addRow() {
        const row = template.content.firstElementChild.cloneNode(true);
        container.appendChild(row);
        return row;
    }

    document.getElementById('addFieldBtn').addEventListener('click', function () {
        addRow().querySelector('input').focus();
    });

    container.addEventListener('click', function (e) {
        if (e.target.classList.contains('remove-field-btn')) {
            e.target.closest('.field-row').remove();
        }
    });

    // Start a new listing with one empty row so it's obvious where fields go.
    if (!container.querySelector('.field-row')) {
        addRow();
    }
});
