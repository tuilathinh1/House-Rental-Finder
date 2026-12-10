const photoInput = document.getElementById('photo-file');
const photoPreview = document.getElementById('photo-preview');
const photoError = document.getElementById('photo-error');
if (photoInput && photoPreview && photoError) {
    let previewUrl = null;
    function clearPreview() {
        if (previewUrl) URL.revokeObjectURL(previewUrl);
        previewUrl = null;
        photoPreview.removeAttribute('src');
        photoPreview.hidden = true;
    }
    photoInput.addEventListener('change', () => {
        clearPreview();
        photoInput.setCustomValidity('');
        photoError.textContent = '';
        photoError.hidden = true;
        const file = photoInput.files && photoInput.files[0];
        if (!file) return;
        let message = '';
        if (file.size > 2 * 1024 * 1024) message = 'Ảnh không được vượt quá 2 MB.';
        else if (file.type && !['image/jpeg', 'image/png'].includes(file.type)) message = 'Chỉ chọn ảnh JPEG hoặc PNG.';
        if (message) {
            photoInput.setCustomValidity(message);
            photoError.textContent = message;
            photoError.hidden = false;
            return;
        }
        previewUrl = URL.createObjectURL(file);
        photoPreview.src = previewUrl;
        photoPreview.hidden = false;
    });
    window.addEventListener('pagehide', clearPreview);
}
