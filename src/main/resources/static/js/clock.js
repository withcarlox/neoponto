document.addEventListener('DOMContentLoaded', (event) => {
    const timeElement = document.getElementById('clock-time');
    const dateElement = document.getElementById('clock-date');

    function updateClock() {
        const now = new Date();

        const timeString = now.toLocaleTimeString('pt-BR', {
            hour: '2-digit',
            minute: '2-digit',
            second: '2-digit'
        });

        const dateString = now.toLocaleDateString('pt-BR', {
            weekday: 'long',
            day: 'numeric',
            month: 'long',
            year: 'numeric'
        });

        if (timeElement) {
            timeElement.textContent = timeString;
        }
        if (dateElement) {
            dateElement.textContent = dateString;
        }
    }
    updateClock();
    setInterval(updateClock, 1000);
});