function next() {
    const day = document.getElementById('day').value;
    sessionStorage.setItem('selectedDay', day);
    window.location.href = 'add-class-time.html';
}