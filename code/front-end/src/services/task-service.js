import axios from 'axios';

const BASE_URL = import.meta.env.VITE_API_URL || "http://localhost:8080/api";

export const listAllTasks = async () => {
    try {
        const response = await axios({
            method: 'get',
            url: `${BASE_URL}/task/listAll`,
            headers: {
                'Content-Type': 'application/json'
            }
        });
        return response;
    } catch (error) {
        console.error("Error getting tasks: ", error);
        throw error;
    }
};

export const listAllByTaskList = async (taskListId) => {
    try {
        const response = await axios({
            method: 'get',
            url: `${BASE_URL}/task/listAllByTaskList?taskListId=${taskListId}`,
            headers: {
                'Content-Type': 'application/json'
            }
        });
        return response;
    } catch (error) {
        console.error("Error getting tasks from this task list: ", error);
        throw error;
    }
};

export const getTaskById = async (taskListId) => {
    try {
        const response = await axios({
            method: 'get',
            url: `${BASE_URL}/task/listAllByTaskList?taskListId=${taskListId}`,
            headers: {
                'Content-Type': 'application/json'
            }
        });
        return response;
    } catch (error) {
        console.error("Error getting task by id: ", error);
        throw error;
    }
};

export const addTask = async (taskListId, task) => {
    try {
        const response = await axios({
            method: 'post',
            url: `${BASE_URL}/task/add?taskListId=${taskListId}`,
            headers: {
                'Content-Type': 'application/json'
            },
            data: task
        });
        return response;
    } catch (error) {
        console.error("Error adding task: ", error);
        throw error;
    }
};

export const editTask = async (taskId, task) => {
    try {
        const response = await axios({
            method: 'put',
            url: `${BASE_URL}/task/edit/${taskId}`,
            headers: {
                'Content-Type': 'application/json'
            },
            data: task
        });
        return response;
    } catch (error) {
        console.error("Error editing task: ", error);
        throw error;
    }
};

export const deleteTask = async (taskId) => {
    try {
        const response = await axios({
            method: 'delete',
            url: `${BASE_URL}/task/delete/${taskId}`,
            headers: {
                'Content-Type': 'application/json'
            }
        });
        return response;
    } catch (error) {
        console.error("Error deleting task: ", error);
        throw error;
    }
};

export const updateTaskCompletion = async (taskId, completed) => {
    try {
        const response = await axios({
            method: 'patch',
            url: `${BASE_URL}/task/${taskId}?completed=${completed}`,
            headers: {
                'Content-Type': 'application/json'
            }
        });
        return response;
    } catch (error) {
        console.error("Error updating task completion status: ", error);
        throw error;
    }
};