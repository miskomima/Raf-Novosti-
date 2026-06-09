import './App.css';
import { BrowserRouter as Router, Routes, Route, Navigate } from "react-router-dom";
import NavigationBar from "./components/NavigationBar";
import { lazy, Suspense } from "react";
import { Spinner } from "react-bootstrap";
import { isAuthenticated } from "./auth.js";
const VestDetaljiPage = lazy(() => import("./pages/VestDetaljiPage"));

const HomePage = lazy(() => import("./pages/HomePage"));
const AllSubjects = lazy(() => import("./pages/AllSubjects"));
const LoginPage = lazy(() => import("./pages/LoginPage"));
const KorisniciPage = lazy(() => import("./pages/KorisniciPage"));
const KategorijePage = lazy(() => import("./pages/KategorijePage"));

const PrivateRoute = ({ element }) => {
    return isAuthenticated() ? element : <Navigate to="/login" />;
};

function App() {
    return (
        <Router>
            <NavigationBar />

            <main className="main-content">
                <Suspense fallback={
                    <div className="text-center mt-5">
                        <Spinner animation="border" role="status" />
                    </div>
                }>
                    <Routes>
                        <Route path="/" element={<HomePage />} />
                        <Route path="/najcitanije" element={<HomePage />} />
                        <Route path="/kategorija/:id" element={<HomePage />} />
                        <Route path="/pretraga" element={<HomePage />} />
                        <Route path="/vesti/:id" element={<VestDetaljiPage />} />
                        <Route path="/tag/:naziv" element={<HomePage />} />

                        <Route path="/login" element={<LoginPage />} />

                        <Route
                            path="/cms/vesti"
                            element={<PrivateRoute element={<AllSubjects />} />}
                        />

                        <Route
                            path="/cms/kategorije"
                            element={<PrivateRoute element={<KategorijePage />} />}
                        />

                        <Route
                            path="/cms/korisnici"
                            element={<PrivateRoute element={<KorisniciPage />} />}
                        />

                        <Route
                            path="/cms/vesti/pretraga"
                            element={<PrivateRoute element={<AllSubjects />} />}
                        />
                    </Routes>
                </Suspense>
            </main>
        </Router>
    );
}

export default App;