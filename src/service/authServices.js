import axios from 'axios';

//Set you Backend BASE URL
const BASE_URL = "http://localhost:8080";


// CREATE AXIOS INSTANCE
const api = axios.create({
    baseURL: BASE_URL,
    headers: {
        'Content-Type': 'application/json'
    },
    withCredentials: true  // Important for handling cookies cross origin
});


//Response interceptor for global error handling
api.interceptors.response.use(
    (response) => response,
    (error) => {
        //Global Error handling
        if (error.response) {
            switch (error.response.status) {
                case 401: //Unauthorized
                    //Redirect user to login or logout
                    authService.logout();
                    window.location.href = '/login';
                    break;

                case 403: //Forbidden
                    console.error("Access forbidden");
                    break;

                case 404: //Resource not found
                    console.error('Resource not found');
                    break;

                case 500: //Server error
                    console.error('Internal server error');
                    break;
            }
        }
        else if (error.request) {
            //request made but not response received
            console.error('No response received', error.request);
        }
        else {
            //Something happened in setting up the request
            console.error('Error in setting up request', error.message);
        }
        return Promise.reject(error);
    }
);

const authService = {

    //Sign up method
    signupNormalUser: async (username, email, password) => {
        try {
            const response = await api.post('/auth/registernormaluser', {
                username,
                email,
                password
            });
            return response.data;
        }
        catch (error) {
            console.error('Signup failed', error);
            throw error;
        }
    },

    //Login method
    login: async (username, password) => {
        try {
            const response = await api.post('/auth/login', {
                username,
                password
            });

            //Fetch current user
            const user = await authService.fetchCurrentUser();

            return {
                ...response.data,
                user
            };
        }
        catch (error) {
            console.error('Logjn failed', error);
            throw error;
        }
    },

    // fetch current user
    fetchCurrentUser: async () => {
        try {
            const response = await api.get('/auth/getcurrentuser');

            //Store userDTO in localstorage for quick access
            localStorage.setItem('user', JSON.stringify(response.data));

            return response.data;
        }
        catch (error) {
            console.error('Error fetching user data', error);

            //If Unauthorized, logout
            if (error.response && error.response.status === 401) {
                await authService.logout();
            }
            return null;
        }
    },

    //get current user from localstorage

    getCurrentUser: () => {
        const user = localStorage.getItem('user');
        try {
            return user ? JSON.parse(user) : null;
        }
        catch (error) {
            console.error('Error pasrsing user data', error);
            return null;
        }
    },

    //Logout method
    logout: async () => {
        try {
            //Call the backend api
            await api.post('/auth/logout');

            //Clear any localstorage or state
            localStorage.removeItem('user');
        }
        catch (error) {
            console.error('Logout failed', error);
        }
    },

    isAuthenticated: async () => {
        try {
            //verify authentication by fetching current user
            const user = await authService.fetchCurrentUser();
            return !!user;
        }
        catch (error) {
            return false;
        }
    },
    updateProfile: async (userData) => {
        try {
            const response = await api.put(`/users/updateuser/${userData.id}`, userData);
            const currentUser = authService.getCurrentUser();
            const updatedUser = { ...currentUser, ...response.data };
            localStorage.setItem('user', JSON.stringify(updatedUser));
        }
        catch (error) {
            console.error('profile update failed', error);
            throw error;
        }
    },

    changePassword: async (currentPassword, newPassword, confirmPassword) => {
        try {

            const currentUser = authService.getCurrentUser();

            if (!currentUser || !currentUser.id) {
                throw new Error("User not Found");
            }

            const response = await api.put(`/users/changepassword/${currentUser.id}`, {
                currentPassword,
                newPassword,
                confirmPassword
            });
            return response.data;
        } catch (error) {
            console.error('Password reset failed', error);
            throw error;
        }
    },

    getAllUsers: async () => {
        try {
            const response = await api.get('/users/getallusers');
            return response.data;
        }
        catch (error) {
            console.error('Failed to fetch all users', error);
            throw error;
        }
    },
    deleteUser: async (userId) => {
        try {
            const response = await api.delete(`/users/deleteuser/${userId}`);
            return response.data;
        }
        catch (error) {
            console.error("Failed to delete the user", error);
            throw error;
        }
    }
};

export { api, authService };










