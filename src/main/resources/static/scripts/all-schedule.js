function load() {
    fetch('/api/schedule/all')
        .then(r => r.json())
        .then(data => {
            if (!data || Object.keys(data).length === 0) {
                sessionStorage.setItem('result', 'Нет данных.');
            } else {
                const orderedDays = [
                    "Понедельник",
                    "Вторник",
                    "Среда",
                    "Четверг",
                    "Пятница",
                    "Суббота",
                    "Воскресенье"
                ];

                let result = '';

                for (const day of orderedDays) {
                    if (!data[day]) continue; // если нет данных на этот день, пропускаем

                    result += ` День: ${day}\n`;

                    const classes = data[day];

                    if (!classes.length) {
                        result += '  Нет занятий\n\n';
                        continue;
                    }

                    for (const c of classes) {
                        const time = c.time || '—';
                        const room = c.roomNumber || '—';
                        const teacher = c.teacher?.fullName || '—';
                        const subject = c.subject?.name || '—';

                        result += ` Время: ${time}\n Аудитория: ${room}\n Преподаватель: ${teacher}\n Предмет: ${subject}\n\n`;
                    }
                }

                sessionStorage.setItem('result', result.trim());
            }

            location.href = 'result.html';
        })
        .catch(e => {
            sessionStorage.setItem('result', 'Ошибка: ' + e);
            location.href = 'result.html';
        });
}