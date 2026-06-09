import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import _axios from '../axiosInstance';

const LoginPage = () => {
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [errorMessage, setErrorMessage] = useState('');
    const navigate = useNavigate();

    const login = async (event) => {
        event.preventDefault();

        try {
            const response = await _axios.post('/api/auth/login', {
                email,
                password,
            });

            localStorage.setItem('jwt', response.data.token);
            localStorage.setItem('korisnik', JSON.stringify(response.data.korisnik));
            navigate('/cms/vesti');
        } catch (error) {
            if (error.response?.status === 403) {
                setErrorMessage('Nalog je neaktivan.');
            } else {
                setErrorMessage('Neispravan email ili lozinka.');
            }
        }
    };

    return (
        <div className="container d-flex justify-content-center align-items-center vh-100">
            <div className="col-md-4">
                <div className="card p-4 shadow">
                    <h2 className="text-center mb-4">Prijava na CMS</h2>

                    {errorMessage && <div className="alert alert-danger">{errorMessage}</div>}

                    <form onSubmit={login}>
                        <div className="mb-3">
                            <input
                                type="email"
                                className="form-control"
                                placeholder="Unesite email"
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                required
                            />
                        </div>

                        <div className="mb-3">
                            <input
                                type="password"
                                className="form-control"
                                placeholder="Unesite lozinku"
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                required
                            />
                        </div>

                        <button type="submit" className="btn btn-primary w-100">
                            Prijavi se
                        </button>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default LoginPage;