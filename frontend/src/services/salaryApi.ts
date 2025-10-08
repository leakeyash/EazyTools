import axios from 'axios';
import type { SalaryRequest, Salary } from '../types/Salary';

const API_URL = 'http://localhost:8080/api';

export const salaryApi = {

    create: async (salaryRequest: SalaryRequest): Promise<Salary> => {
        const response = await axios.post<Salary>(`${API_URL}/salary/calculate`, salaryRequest);
        return response.data;
    }
};