import axios from 'axios';
import type { Todo } from '../types/Todo';

const API_URL = 'http://localhost:8080/api';

export const todoApi = {
    getAll: async () => {
        const response = await axios.get<Todo[]>(`${API_URL}/todos`);
        return response.data;
    },

    create: async (todo: Todo) => {
        const response = await axios.post<Todo>(`${API_URL}/todos`, todo);
        return response.data;
    },

    update: async (todo: Todo) => {
        const response = await axios.put<Todo>(`${API_URL}/todos/${todo.id}`, todo);
        return response.data;
    },

    delete: async (id: number) => {
        await axios.delete(`${API_URL}/todos/${id}`);
    }
};