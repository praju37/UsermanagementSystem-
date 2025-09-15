import { useEffect, useState } from "react"
import { authService } from '../service/authServices';
import '../styles/Dashboard.css';

// Password Change Modal Component (keep existing code)
const PasswordChangeModal = ({ isOpen, onClose, onSave }) => {
    const [currentPassword, setCurrentPassword] = useState('');
    const [newPassword, setNewPassword] = useState('');
    const [confirmPassword, setConfirmPassword] = useState('');
    const [error, setError] = useState('');

    const handleSave = async () => {
        // Basic validation
        if (newPassword !== confirmPassword) {
            setError('New passwords do not match');
            return;
        }

        try {
            // You might want to add a method in authService to handle password change
            // This is a placeholder - adjust according to your actual API
            await authService.changePassword(confirmPassword, currentPassword, newPassword);
            onSave();
            onClose();
        } catch (err) {
            setError(err.response?.data?.message || 'Failed to change password');
        }
    };

    if (!isOpen) return null;

    return (
        <div className="modal-overlay">
            <div className="modal-content">
                <h2>Change Password</h2>
                {error && <div className="error-message">{error}</div>}
                <div className="form-group">
                    <label>Current Password</label>
                    <input
                        type="password"
                        value={currentPassword}
                        onChange={(e) => setCurrentPassword(e.target.value)}
                    />
                </div>
                <div className="form-group">
                    <label>New Password</label>
                    <input
                        type="password"
                        value={newPassword}
                        onChange={(e) => setNewPassword(e.target.value)}
                    />
                </div>
                <div className="form-group">
                    <label>Confirm New Password</label>
                    <input
                        type="password"
                        value={confirmPassword}
                        onChange={(e) => setConfirmPassword(e.target.value)}
                    />
                </div>
                <div className="modal-actions">
                    <button className="btn btn-secondary" onClick={onClose}>
                        Cancel
                    </button>
                    <button className="btn btn-primary" onClick={handleSave}>
                        Save
                    </button>
                </div>
            </div>
        </div>
    );
};

const UsersTable = () => {
    const [allusers, setAllUsers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        const fetchAllUsers = async () => {
            try {
                const response = await authService.getAllUsers();
                setAllUsers(response);
                setLoading(false);
            }
            catch (error) {
                setError('Failed to get users');
                setLoading(false);
            }
        };
        fetchAllUsers();

    }, []);

    if (loading) return <div>loading users...</div>
    if (error) return <div className="error-message"> {errorr} </div>

    const handleDeleteUser = async (userId) => {
        try {
            await authService.deleteUser(userId);
            setAllUsers(allusers.filter(user => user.id !== userId));
        }
        catch (error) {
            console.error('Failed to delete the user');
        }
    };

    return (

        <div className="users-table-container">
            <h3>Manage All users</h3>
            <table className="users-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Username</th>
                        <th>Email</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    {allusers.map(user => (
                        <tr key={user.id}>
                            <td>{user.id}</td>
                            <td>{user.username}</td>
                            <td>{user.email}</td>
                            <td>
                                <button className="btn btn-danger"
                                    onClick={() => handleDeleteUser(user.id)}
                                >
                                    DELETE USER
                                </button>
                            </td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
};

const Dashboard = () => {

    const [user, setUser] = useState(null);
    const [activeSection, setActiveSection] = useState('home');
    const [loading, setLoading] = useState(true);

    //Admin
    const [isAdmin, setIsAdmin] = useState(false);

    //Profile Editing status
    const [isEditing, setIsEditing] = useState(false);
    const [editedUser, setEditedUser] = useState({});

    //Password modal
    const [isPasswordModalOpen, setIsPasswordModalOpen] = useState(false);

    useEffect(() => {
        const fetchUserData = async () => {
            try {
                const currentUser = authService.getCurrentUser();
                setUser(currentUser);
                setEditedUser(currentUser);

                //check if the user role is Admin or user
                const userRoles = currentUser.roles || [];
                setIsAdmin(userRoles.includes('ROLE_ADMIN'))
            }
            catch (error) {
                console.error('Error fetching user data', error);
            }
            finally {
                setLoading(false);
            }
        };

        fetchUserData();

    }, []);

    const handleEditToggle = () => {
        setIsEditing(!isEditing);
    }

    const handleInputChange = (e) => {
        const { name, value } = e.target;
        setEditedUser(prev => ({
            ...prev,
            [name]: value
        }));
    };

    const handleSaveProfile = async () => {
        try {
            await authService.updateProfile(editedUser);
            setUser(editedUser);
            setIsEditing(false);
        }
        catch (error) {
            console.error('Failed to update profile', error);
        }
    };

    const handleCancelEdit = () => {
        setEditedUser(user);
        setIsEditing(false);
    };

    if (loading) {
        return <div className="loading-spinner">loading...</div>
    }



    return (

        <div className="dashboard-container">
            <div className="dashboard-sidebar">
                <div className={`dashboard-menu-item ${activeSection === 'home' ? 'active' : ''}`}
                    onClick={() => setActiveSection('home')}
                >
                    HOME
                </div>

                <div className={`dashboard-menu-item ${activeSection === 'profile' ? 'active' : ''}`}
                    onClick={() => setActiveSection('profile')}
                >
                    PROFILE
                </div>

                <div className={`dashboard-menu-item ${activeSection === 'settings' ? 'active' : ''}`}
                    onClick={() => setActiveSection('settings')}
                >
                    SETTINGS
                </div>

                {isAdmin && (
                    <div className={`dashboard-menu-item ${activeSection === 'users' ? 'active' : ''}`}
                        onClick={() => setActiveSection('users')}
                    >
                        USERS
                    </div>
                )}
            </div>
            <div className="dashboard-content">
                {activeSection === 'home' && (
                    <div className="dashboard-home">
                        <h2> Welcome, {user.username} </h2>
                        <p>SOME CONTENT</p>

                    </div>
                )}

                {activeSection === 'profile' && (
                    <div className="dashboard-profile">
                        <h2>User Profile Information</h2>
                        <div className="profile-details">
                            <div className="profile-field">
                                <label>Username:</label>
                                <input
                                    type="text"
                                    name="username"
                                    value={isEditing ? editedUser.username : user.username}
                                    onChange={handleInputChange}
                                    readOnly={!isEditing}
                                />
                            </div>
                            <div className="profile-field">
                                <label>Email:</label>
                                <input
                                    type="email"
                                    name="email"
                                    value={isEditing ? editedUser.email : user.email}
                                    onChange={handleInputChange}
                                    readOnly={!isEditing}
                                />
                            </div>
                            <div className="profile-actions">
                                {!isEditing ? (
                                    <>
                                        <button className="btn btn-primary"
                                            onClick={handleEditToggle}
                                        >
                                            EDIT
                                        </button>

                                        <button className="btn btn-secondary"
                                            onClick={() => setIsPasswordModalOpen(true)}
                                        >
                                            CHANGE PASSWORD
                                        </button>
                                    </>
                                ) : (
                                    <>
                                        <button className="btn btn-primary"
                                            onClick={handleSaveProfile}
                                        >
                                            SAVE
                                        </button>

                                        <button className="btn btn-secondary"
                                            onClick={handleCancelEdit}
                                        >
                                            CANCEL
                                        </button>
                                    </>
                                )}
                            </div>
                        </div>
                    </div>
                )}
                {activeSection === 'settings' && (
                    <div className="dashboard-setting">
                        <h2> Settings </h2>
                        <p>SOME SETTINGS CONTENT</p>
                    </div>
                )}
                {
                    activeSection === 'users' && isAdmin && (
                        <UsersTable />
                    )
                }
            </div>
            <PasswordChangeModal
                isOpen={isPasswordModalOpen}
                onClose={() => setIsPasswordModalOpen(false)}
                onSave={() => {
                    console.log('Password Changed Successfully')
                }}
            />
        </div>
    );
};

export default Dashboard;