// Конфиг
const API_BASE = 'http://localhost:8081/api';
let currentPersonId = null;
let currentPhotoFile = null;
let pendingDeleteId = null;
let allPersonsCache = [];

// Запуск при загрузке
window.onload = function() {
    loadDashboard();
};

// Навигация
function showPage(pageId, skipReset = false) {
    // Скрыть все страницы
    document.querySelectorAll('.page').forEach(page => {
        page.classList.remove('active');
    });

    // Показать выбранную страницу
    document.getElementById(pageId).classList.add('active');

    // Обновить активную кнопку в навигации
    document.querySelectorAll('.nav-btn').forEach(btn => {
        btn.classList.remove('active');

        // ищем кнопку с нужным pageId в onclick атрибуте
        const onclickAttr = btn.getAttribute('onclick');
        if (onclickAttr && onclickAttr.includes(`'${pageId}'`)) {
            btn.classList.add('active');
        }
    });

    // Загрузить данные для страницы
    switch(pageId) {
        case 'dashboard':
            loadDashboard();
            break;
        case 'all':
            loadAllPersons();
            break;
        case 'add':
            if (!skipReset) {
                resetForm();
            }
            break;
    }
}

// Загрузка главной страницы
async function loadDashboard() {
    try {
        const todayRes = await fetch(`${API_BASE}/birthday/today`);
        const upcomingRes = await fetch(`${API_BASE}/birthday/upcoming`);

        const today = await todayRes.json();
        const upcoming = await upcomingRes.json();

        renderPersonList(today.data, 'today-list', 'Сегодня нет именинников');
        renderPersonList(upcoming.data, 'upcoming-list', 'Нет ближайших дней рождения');

    } catch (error) {
        console.error('Ошибка:', error);
        showMessage('Ошибка загрузки данных', 'error');
    }
}

// Загрузка всех дней рождения(Red)
async function loadAllPersons() {
    try {
        const response = await fetch(`${API_BASE}/birthday`);
        const data = await response.json();

        // Сохраняем в кэш для фильтрации и сортировки на клиенте
        allPersonsCache = data.data || [];

        // Применяем текущие фильтры и сортировку
        applyFilters();

    } catch (error) {
        console.error('Ошибка:', error);
        showMessage('Ошибка загрузки данных', 'error');
    }
}

// Поиск
async function searchPersons() {
    applyFilters();
}



// Отображение списка
function renderPersonList(persons, containerId, emptyMessage) {
    const container = document.getElementById(containerId);

    if (!persons || persons.length === 0) {
        container.innerHTML = `<div class="empty-list">${emptyMessage}</div>`;
        return;
    }

    container.innerHTML = persons.map(person => {
        const statusClass = getStatusClass(person.status);
        const statusText = getStatusText(person.status);

        return `
            <div class="person-card">
                ${person.photoUrl ?
            `<img src="${person.photoUrl}" class="person-photo" alt="${person.firstName}">` :
            `<div class="no-photo">${person.firstName.charAt(0)}${person.lastName.charAt(0)}</div>`
        }
                <div class="person-info">
                    <div class="person-name">${person.firstName} ${person.lastName}</div>
                    <div class="person-details">
                        Дата рождения: ${formatDate(person.birthDate)}<br>
                        Возраст: ${person.age} лет<br>
                        Дней до ДР: ${person.daysUntilBirthday || '-'}
                    </div>
                    <span class="status-badge ${statusClass}">${statusText}</span>
                    <div class="person-actions">
                        <button onclick="editPerson(${person.id})" class="action-btn edit-btn">Изменить</button>
                        <button onclick="deletePerson(${person.id}, '${person.firstName} ${person.lastName}')" 
                                class="action-btn delete-btn">Удалить</button>
                    </div>
                </div>
            </div>
        `;
    }).join('');
}

// Получение CSS класса статуса
function getStatusClass(status) {
    switch(status) {
        case 'TODAY': return 'today';
        case 'UPCOMING': return 'upcoming';
        case 'PAST_THIS_YEAR': return 'past';
        case 'FUTURE': return 'future';
        default: return '';
    }
}

// Получение текста статуса(мб надо было на сервере это добавить)
function getStatusText(status) {
    switch(status) {
        case 'TODAY': return 'Сегодня';
        case 'UPCOMING': return 'Наступит в течении 30 дней';
        case 'PAST_THIS_YEAR': return 'Прошел в этом году';
        case 'FUTURE': return 'Будет в будущем';
        default: return '';
    }
}

// Форматирование даты
function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleDateString('ru-RU');
}

// Сброс формы
function resetForm() {
    document.getElementById('person-form').reset();
    document.getElementById('person-id').value = '';
    document.getElementById('form-title').textContent = 'Добавить человека';
    currentPhotoFile = null;
    currentPersonId = null;

    // удаляем превью
    const photoPreview = document.getElementById('photo-preview');
    if (photoPreview) {
        photoPreview.remove();
    }
}

// Редактирование профиля
async function editPerson(id) {
    try {
        console.log('Редактирование пользователя с ID:', id);

        const response = await fetch(`${API_BASE}/birthday/${id}`);

        if (!response.ok) {
            throw new Error(`HTTP ${response.status}: ${await response.text()}`);
        }

        const result = await response.json();
        const person = result.data;

        console.log('Данные пользователя:', person);

        // Заполняем форму данными пользователя
        currentPersonId = person.id;
        document.getElementById('person-id').value = person.id;
        document.getElementById('first-name').value = person.firstName || '';
        document.getElementById('last-name').value = person.lastName || '';
        document.getElementById('birth-date').value = person.birthDate || '';
        document.getElementById('email').value = person.email || '';
        document.getElementById('phone').value = person.phone || '';

        // Обновляем заголовок формы
        document.getElementById('form-title').textContent = 'Изменить данные: ' + person.firstName + ' ' + person.lastName;

        // Удаляем старое
        const oldPhotoPreview = document.getElementById('photo-preview');
        if (oldPhotoPreview) {
            oldPhotoPreview.remove();
        }

        // Показываем фото пользователя если оно есть
        if (person.photoUrl) {
            console.log('URL фото:', person.photoUrl);
            // Очищаем текущий input файла
            document.getElementById('photo').value = '';

            //превью
            const formGroup = document.querySelector('.form-group');
            if (formGroup) {
                const preview = document.createElement('div');
                preview.id = 'photo-preview';
                preview.innerHTML = `
                    <p>Текущее фото:</p>
                    <img src="${person.photoUrl}" style="max-width: 200px; border-radius: 8px; margin-top: 10px;">
                    <p style="font-size: 12px; color: #666; margin-top: 5px;">
                        Выберите новое фото для замены
                    </p>
                `;
                // Вставляем перед полем выбора фото
                const photoInput = document.getElementById('photo');
                if (photoInput && photoInput.parentNode) {
                    photoInput.parentNode.insertBefore(preview, photoInput);
                }
            }
        } else {
            // Если фото нет удаляем превью
            const photoPreview = document.getElementById('photo-preview');
            if (photoPreview) {
                photoPreview.remove();
            }
        }

        // Переключаемся на страницу редактирования с параметром skipReset = true
        showPage('add', true);

    } catch (error) {
        console.error('Ошибка загрузки данных:', error);
        showMessage('Ошибка загрузки данных: ' + error.message, 'error');
    }
}

// Сохранение(робит)
async function savePerson(event) {
    event.preventDefault();

    // Валидация
    const firstName = document.getElementById('first-name').value.trim();
    const lastName = document.getElementById('last-name').value.trim();
    const birthDate = document.getElementById('birth-date').value;

    if (!firstName || !lastName || !birthDate) {
        showMessage('Заполните обязательные поля (Имя, Фамилия, Дата рождения)', 'error');
        return;
    }

    const personData = {
        firstName: firstName,
        lastName: lastName,
        birthDate: birthDate,
        email: document.getElementById('email').value.trim() || null,
        phone: document.getElementById('phone').value.trim() || null,
    };

    // Получить файл фото
    const photoInput = document.getElementById('photo');
    if (photoInput.files.length > 0) {
        currentPhotoFile = photoInput.files[0];
        // Проверка размера файла (макс 10MB)
        if (currentPhotoFile.size > 10 * 1024 * 1024) {
            showMessage('Файл слишком большой (макс. 10MB)', 'error');
            return;
        }
    }

    try {
        let response;
        let result;

        if (currentPersonId) {
            // Обновление
            response = await fetch(`${API_BASE}/birthday/${currentPersonId}`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json'
                },
                body: JSON.stringify(personData)
            });

            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(`HTTP ${response.status}: ${errorText}`);
            }

            result = await response.json();

            // Загрузка фото
            if (currentPhotoFile) {
                await uploadPhoto(currentPersonId);
            }

            showMessage('Данные обновлены', 'success');
        } else {
            // Создание
            response = await fetch(`${API_BASE}/birthday`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json'
                },
                body: JSON.stringify(personData)
            });

            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(`HTTP ${response.status}: ${errorText}`);
            }

            result = await response.json();
            const newId = result.data.id;

            // Загрузка фото
            if (currentPhotoFile) {
                await uploadPhoto(newId);
            }

            showMessage('Человек добавлен', 'success');
        }

        // Возврат на главную
        resetForm(); //чтобы очистить и превью
        showPage('dashboard');
        loadDashboard();

    } catch (error) {
        console.error('Ошибка сохранения:', error);
        showMessage('Ошибка сохранения: ' + error.message, 'error');
    }
}

async function uploadPhoto(personId) {
    if (!currentPhotoFile || !personId) {
        console.log('Нет файла или ID для загрузки');
        return;
    }

    const formData = new FormData();
    formData.append('file', currentPhotoFile);

    try {
        console.log('Загрузка фото для пользователя:', personId);

        const response = await fetch(`${API_BASE}/files/upload/${personId}`, {
            method: 'POST',
            body: formData
        });

        console.log('Статус ответа:', response.status);
        console.log('Content-Type:', response.headers.get('Content-Type'));

        let resultText;
        let resultData;

        resultText = await response.text();
        console.log('Текст ответа:', resultText);

        // Пытаемся распарсить как JSON
        try {
            resultData = JSON.parse(resultText);
        } catch (e) {
            // Если не JSON
            resultData = { message: resultText };
        }

        if (!response.ok) {
            throw new Error(`Ошибка загрузки фото (${response.status}): ${resultData.message || resultText}`);
        }
        console.log('Фото загружено успешно:', resultData);
    } catch (error) {
        console.error('Ошибка загрузки фото:', error);
    }
}

// Удаление(робит)
function deletePerson(id, name) {
    pendingDeleteId = id;
    document.getElementById('delete-message').textContent =
        `Удалить ${name}? Это действие нельзя отменить.`;
    document.getElementById('delete-modal').classList.add('show');
}

// Подтверждение удаления(робит)
async function confirmDelete() {
    if (!pendingDeleteId) return;

    try {
        await fetch(`${API_BASE}/birthday/${pendingDeleteId}`, {
            method: 'DELETE'
        });

        showMessage('Удалено успешно', 'success');
        closeModal();

        // Обновить данные
        loadDashboard();
        loadAllPersons();

    } catch (error) {
        console.error('Ошибка:', error);
        showMessage('Ошибка удаления', 'error');
    }
}

// Закрытие модального окна
function closeModal() {
    document.getElementById('delete-modal').classList.remove('show');
    pendingDeleteId = null;
}

// Показать сообщение
function showMessage(text, type) {
    const message = document.getElementById('message');
    message.textContent = text;
    message.className = `message ${type}`;
    message.style.display = 'block';

    setTimeout(() => {
        message.style.display = 'none';
    }, 3000);
}



// Применение фильтров и сортировки
function applyFilters() {
    if (allPersonsCache.length === 0) {
        document.getElementById('all-list').innerHTML = '';
        const emptyContainer = document.getElementById('all-empty');
        if (emptyContainer) emptyContainer.style.display = 'block';
        return;
    }

    let filteredPersons = [...allPersonsCache];

    // Фильтрация по поисковому запросу (только имя и фамилия)
    const searchQuery = document.getElementById('search').value.toLowerCase().trim();
    if (searchQuery) {
        filteredPersons = filteredPersons.filter(person => {
            const fullName = (person.firstName + ' ' + person.lastName).toLowerCase();
            const firstName = person.firstName.toLowerCase();
            const lastName = person.lastName.toLowerCase();

            return fullName.includes(searchQuery) ||
                firstName.includes(searchQuery) ||
                lastName.includes(searchQuery);
        });
    }

    //Фильтрация по статусу
    const statusFilter = document.getElementById('status-filter').value;
    if (statusFilter !== 'ALL') {
        filteredPersons = filteredPersons.filter(person => person.status === statusFilter);
    }

    //Сортировка
    const nameSort = document.getElementById('name-sort').value;
    const dateSort = document.getElementById('date-sort').value;

    //Сортировка по имени
    if (nameSort !== 'NONE') {
        filteredPersons.sort((a, b) => {
            switch(nameSort) {
                case 'FIRST_NAME_ASC':
                    return a.firstName.localeCompare(b.firstName);
                case 'FIRST_NAME_DESC':
                    return b.firstName.localeCompare(a.firstName);
                case 'LAST_NAME_ASC':
                    return a.lastName.localeCompare(b.lastName);
                case 'LAST_NAME_DESC':
                    return b.lastName.localeCompare(a.lastName);
                default:
                    return 0;
            }
        });
    }

    // сортировка по дате/возрасту (имеет приоритет над сортировкой по имени)
    if (dateSort !== 'NONE') {
        filteredPersons.sort((a, b) => {
            switch(dateSort) {
                case 'DAYS_ASC':
                    return (a.daysUntilBirthday || 999) - (b.daysUntilBirthday || 999);
                case 'DAYS_DESC':
                    return (b.daysUntilBirthday || 999) - (a.daysUntilBirthday || 999);
                case 'BIRTHDATE_ASC':
                    return new Date(a.birthDate) - new Date(b.birthDate);
                case 'BIRTHDATE_DESC':
                    return new Date(b.birthDate) - new Date(a.birthDate);
                case 'AGE_ASC':
                    return (a.age || 0) - (b.age || 0);
                case 'AGE_DESC':
                    return (b.age || 0) - (a.age || 0);
                default:
                    return 0;
            }
        });
    }

    // 4. Отображение результатов
    renderFilteredPersons(filteredPersons);
}

// Отображение отфильтрованного списка
function renderFilteredPersons(persons) {
    const container = document.getElementById('all-list');
    const emptyContainer = document.getElementById('all-empty');

    if (!persons || persons.length === 0) {
        container.innerHTML = '';
        if (emptyContainer) emptyContainer.style.display = 'block';
        return;
    }

    if (emptyContainer) emptyContainer.style.display = 'none';

    // Обновляем информацию о фильтрах
    const searchQuery = document.getElementById('search').value;
    const statusFilter = document.getElementById('status-filter').value;
    const statusText = getStatusText(statusFilter);

    let filterInfo = `Найдено: ${persons.length} из ${allPersonsCache.length}`;
    if (searchQuery) {
        filterInfo += ` по запросу "${searchQuery}"`;
    }
    if (statusFilter !== 'ALL') {
        filterInfo += `, статус: ${statusText}`;
    }

    const infoElement = document.getElementById('filter-info');
    if (infoElement) {
        infoElement.textContent = filterInfo;
    }

    // Отображаем список
    renderPersonList(persons, 'all-list', 'Ничего не найдено');
}

// Сброс фильтров
function resetFilters() {
    document.getElementById('search').value = '';
    document.getElementById('status-filter').value = 'ALL';
    document.getElementById('name-sort').value = 'NONE';
    document.getElementById('date-sort').value = 'NONE';
    applyFilters();
}

window.onload = function() {
    loadDashboard();
    // Инициализация фильтров
    document.getElementById('status-filter').value = 'ALL';
    document.getElementById('name-sort').value = 'NONE';
    document.getElementById('date-sort').value = 'NONE';
};