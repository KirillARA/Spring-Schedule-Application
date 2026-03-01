window.onload = () => {
    const day = sessionStorage.getItem('selectedDay');
    if (!day) {
        location.href = 'add-class-day.html';
        return;
    }

    const sel   = document.getElementById('time');
    const btn   = document.getElementById('next');
    const loadP = document.getElementById('loading');

    fetch(`/api/schedule/available-times?day=${encodeURIComponent(day)}`)
        .then(r => r.json())
        .then(times => {
            loadP.style.display = 'none';
            sel.innerHTML = '';
            if (times.length === 0) {
                sel.innerHTML = '<option disabled selected>Нет свободного времени</option>';
                return;
            }
            times.forEach(t => {
                sel.insertAdjacentHTML('beforeend',
                    `<option value="${t}">${t}</option>`);
            });
            sel.disabled = false;
            btn.disabled = false;
        })
        .catch(e => {
            console.error(e);
            sel.innerHTML = '<option disabled selected>Ошибка загрузки</option>';
        });
};
function goNext() {
    const time = document.getElementById('time').value;
    sessionStorage.setItem('selectedTime', time);
    location.href = 'add-class-form.html';
}