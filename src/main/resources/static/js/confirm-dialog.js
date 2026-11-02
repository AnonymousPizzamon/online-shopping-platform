// Asks "are you sure?" in an in-page Bootstrap dialog before submitting any
// <form data-confirm="Question?">. The browser's own confirm() is avoided on
// purpose: once someone ticks "prevent this page from creating additional
// dialogs", confirm() returns false forever and the button stops working.
//
// Optional: data-confirm-button="Delete" sets the confirm button's label.
document.addEventListener('DOMContentLoaded', function () {
    if (!document.querySelector('form[data-confirm]')) {
        return;
    }

    const modalEl = document.createElement('div');
    modalEl.className = 'modal fade';
    modalEl.tabIndex = -1;
    modalEl.setAttribute('aria-hidden', 'true');
    modalEl.setAttribute('aria-labelledby', 'confirmDialogTitle');
    modalEl.innerHTML =
        '<div class="modal-dialog modal-dialog-centered">' +
        '  <div class="modal-content">' +
        '    <div class="modal-header">' +
        '      <h2 class="modal-title h5" id="confirmDialogTitle">Are you sure?</h2>' +
        '      <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>' +
        '    </div>' +
        '    <div class="modal-body"></div>' +
        '    <div class="modal-footer">' +
        '      <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancel</button>' +
        '      <button type="button" class="btn btn-danger" data-confirm-ok>Confirm</button>' +
        '    </div>' +
        '  </div>' +
        '</div>';
    document.body.appendChild(modalEl);

    const body = modalEl.querySelector('.modal-body');
    const okButton = modalEl.querySelector('[data-confirm-ok]');
    const modal = window.bootstrap ? new bootstrap.Modal(modalEl) : null;
    let pendingForm = null;

    document.addEventListener('submit', function (event) {
        const form = event.target;
        if (!form.matches('form[data-confirm]')) {
            return;
        }
        event.preventDefault();
        if (!modal) {
            // Bootstrap's script didn't load (offline?): don't block the action.
            form.submit();
            return;
        }
        pendingForm = form;
        body.textContent = form.dataset.confirm;
        okButton.textContent = form.dataset.confirmButton || 'Confirm';
        modal.show();
    });

    okButton.addEventListener('click', function () {
        const form = pendingForm;
        pendingForm = null;
        modal.hide();
        // form.submit() skips the submit event, so this doesn't ask again.
        if (form) {
            form.submit();
        }
    });

    // Put focus on Cancel, the safe choice, when the dialog opens.
    modalEl.addEventListener('shown.bs.modal', function () {
        modalEl.querySelector('.btn-outline-secondary').focus();
    });
});
