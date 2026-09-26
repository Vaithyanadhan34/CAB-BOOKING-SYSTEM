document.addEventListener('DOMContentLoaded', () => {
  const timeInputs = document.querySelectorAll('input[type="datetime-local"]');
  timeInputs.forEach((input) => {
    if (!input.value) {
      input.min = new Date().toISOString().slice(0, 16);
    }
  });
});
