document.querySelectorAll('.photo-choice').forEach(button => {
  button.addEventListener('click', () => {
    const main = document.getElementById('main-photo');
    if (main) main.src = button.dataset.photo;
  });
});
