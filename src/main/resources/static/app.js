const API_BASE_URL = 'http://localhost:8080/api';

// --- Initialization ---
document.addEventListener('DOMContentLoaded', () => {
    loadTasks();
    loadCalendar();

    const today = new Date().toISOString().split('T')[0];

    // 2. Set the 'min' attribute so past dates are grayed out and unclickable
    document.getElementById('task-date').min = today;
    document.getElementById('meeting-date').min = today;

    // Event Listener for Adding Task
    document.getElementById('add-task-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const title = document.getElementById('task-title').value;
        const dueDate = document.getElementById('task-date').value;

        const response = await fetch(`${API_BASE_URL}/tasks`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ title, dueDate })
        });

        if (response.ok) {
            document.getElementById('add-task-form').reset();
            await loadTasks();
        }
    });

    // Event Listener for Saving Meeting
    document.getElementById('meeting-form').addEventListener('submit', async (e) => {
        e.preventDefault();

        const taskId = document.getElementById('meeting-task-id').value;
        const meetingDate = document.getElementById('meeting-date').value;

        // Convert 12-hour AM/PM format to 24-hour LocalTime format for the Java backend
        let hour = parseInt(document.getElementById('meeting-hour').value);
        const minute = document.getElementById('meeting-minute').value;
        const ampm = document.getElementById('meeting-ampm').value;

        if (ampm === 'PM' && hour !== 12) hour += 12;
        if (ampm === 'AM' && hour === 12) hour = 0;

        const meetingTime = `${hour.toString().padStart(2, '0')}:${minute}:00`;
        const attendees = document.getElementById('meeting-attendees').value;

        const response = await fetch(`${API_BASE_URL}/meetings`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ taskId, meetingDate, meetingTime, attendees })
        });

        if (response.ok) {
            closeModal();
            await loadCalendar();
        }
    });
});

// --- API Calls & DOM Rendering ---

async function loadTasks() {
    const response = await fetch(`${API_BASE_URL}/tasks`);
    const tasks = await response.json();
    const container = document.getElementById('tasks-container');
    container.innerHTML = ''; // Clear current list

    tasks.forEach(task => {
        // Build task card. Notice how we apply 'task-completed' class if done.
        const div = document.createElement('div');
        div.className = `bg-white border border-gray-200 rounded p-4 flex justify-between items-center ${task.completed ? 'task-completed' : ''}`;

        div.innerHTML = `
            <span class="task-text">${task.title} — ${task.dueDate}</span>
            <div class="flex gap-2">
                ${!task.completed ? `<button onclick="completeTask(${task.id})" class="bg-emerald-700 text-white px-4 py-1 rounded text-sm hover:bg-emerald-800">Done</button>` : ''}
                <button onclick="openModal(${task.id}, '${task.title}')" class="border border-gray-300 text-gray-600 px-4 py-1 rounded text-sm hover:bg-gray-50">Create Meeting</button>
            </div>
        `;
        container.appendChild(div);
    });
}

async function completeTask(taskId) {
    const response = await fetch(`${API_BASE_URL}/tasks/${taskId}/complete`, { method: 'PUT' });
    if (response.ok) {
        await loadTasks();     // Re-render task list to show strikethrough
        await loadCalendar();  // Update calendar with the completed task
    }
}

async function loadCalendar() {
    const response = await fetch(`${API_BASE_URL}/calendar`);
    const items = await response.json();
    const container = document.getElementById('calendar-container');
    container.innerHTML = '';

    items.forEach(item => {
        const div = document.createElement('div');
        // Apply styling based on whether it's a TASK (green) or MEETING (blue)
        if (item.type === 'TASK') {
            div.className = 'bg-green-100 text-green-800 p-3 rounded flex items-center gap-2';
            div.innerHTML = `<span>☑</span> ${item.text}`;
        } else {
            div.className = 'bg-cyan-100 text-cyan-800 p-3 rounded flex items-center gap-2';
            div.innerHTML = `<span>📌</span> ${item.text}`;
        }
        container.appendChild(div);
    });
}

// --- Modal Logic ---
function openModal(taskId, taskTitle) {
    document.getElementById('meeting-modal').classList.remove('hidden');
    document.getElementById('meeting-task-id').value = taskId;
    document.getElementById('meeting-task-title').value = taskTitle;
}

function closeModal() {
    document.getElementById('meeting-modal').classList.add('hidden');
    document.getElementById('meeting-form').reset();
}