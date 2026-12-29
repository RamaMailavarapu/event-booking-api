class EventApiClient {
    constructor(config = {}) {
        this.baseUrl = config.baseUrl || '';
        this.timeout = config.timeout || 30000;
    }

    async createEvent(event) {
        return this.request('POST', '/api/events', event);
    }

    async getAllEvents(username = '') {
    const query = username ? `?username=${encodeURIComponent(username)}` : '';
    return this.request('GET', `/api/events${query}`);
    }

    async getEventById(id, username = '') {
    const query = username ? `?username=${encodeURIComponent(username)}` : '';
    return this.request('GET', `/api/events/${id}${query}`);
    }

    async searchByType(type) {
        return this.request('GET', `/api/events/search/type/${encodeURIComponent(type)}`);
    }

    async searchByVenue(venue) {
        return this.request('GET', `/api/events/search/venue/${encodeURIComponent(venue)}`);
    }

    async searchByDate(date) {
        return this.request('GET', `/api/events/search/date/${encodeURIComponent(date)}`);
    }

    async registerForEvent(id, username) {
    return this.request('POST', `/api/events/${id}/register`, { username });
    }
    async unregisterFromEvent(id, username) {
    return this.request('DELETE', `/api/events/${id}/register`, { username });
    }
    async getRegisteredEvents(username) {
    return this.request('GET', `/api/events/registered/${encodeURIComponent(username)}`);
    }

    async updateEvent(id, updates) {
        return this.request('PUT', `/api/events/${id}`, updates);
    }

    async deleteEvent(id) {
        return this.request('DELETE', `/api/events/${id}`);
    }

    async login(username, password) {
        return this.request('POST', '/api/auth/login', { username, password });
    }

    async registerUser(userData) {
        return this.request('POST', '/api/auth/register', userData);
    }

    async request(method, endpoint, body = null) {
        const url = this.baseUrl + endpoint;

        const token = localStorage.getItem('token');
        const headers = {
            'Content-Type': 'application/json'
        };

        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }

        const options = {
            method,
            headers
        };

        if (body) {
            options.body = JSON.stringify(body);
        }

        try {
            const controller = new AbortController();
            const timeoutId = setTimeout(() => controller.abort(), this.timeout);

            const response = await fetch(url, {
                ...options,
                signal: controller.signal
            });

            clearTimeout(timeoutId);

            const contentType = response.headers.get('content-type') || '';
            let responseBody = null;

            if (contentType.includes('application/json')) {
                responseBody = await response.json();
            } else {
                responseBody = await response.text();
            }

            if (!response.ok) {
                const message =
                    (responseBody && responseBody.message) ||
                    (responseBody && responseBody.error) ||
                    `HTTP ${response.status}`;
                throw new Error(message);
            }

            return responseBody;
        } catch (error) {
            if (error.name === 'AbortError') {
                throw new Error('Request timeout');
            }
            throw error;
        }
    }
    
    async rateEvent(id, username, rating, comment) {
    return this.request('POST', `/api/events/${id}/rate`, { username, rating, comment });
    }

    async getRatingsForEvent(id) {
    return this.request('GET', `/api/events/${id}/ratings`);
    }
    
    async submitEventRequest(eventData) {
        return this.request('POST', '/api/events/submit', eventData);
    }

    async getMySubmittedEvents(username) {
        return this.request('GET', `/api/events/my-submissions/${encodeURIComponent(username)}`);
    }

async getPendingEvents() {
    return this.request('GET', '/api/events/pending');
}

async approveEvent(id, comment) {
    return this.request('PUT', `/api/events/${id}/approve`, { comment });
}

async rejectEvent(id, comment) {
    return this.request('PUT', `/api/events/${id}/reject`, { comment });
}

async getAllEventsForAdmin() {
    return this.request('GET', '/api/events/admin/all');
}
}