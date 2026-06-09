import { useEffect, useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { Navbar, Nav, Container, Button, Form, NavDropdown } from "react-bootstrap";
import { isAuthenticated, logout } from "../auth.js";
import _axios from "../axiosInstance";

const NavigationBar = () => {
    const location = useLocation();
    const navigate = useNavigate();

    const [kategorije, setKategorije] = useState([]);

    const korisnik = JSON.parse(localStorage.getItem("korisnik"));
    const tip = korisnik?.tip;
    const punoIme = korisnik
        ? `${korisnik.ime} ${korisnik.prezime}`
        : "";

    const isCms = location.pathname.startsWith("/cms");
    const loggedIn = isAuthenticated();

    useEffect(() => {
        const fetchKategorije = async () => {
            try {
                const response = await _axios.get("/api/kategorije");
                setKategorije(response.data);
            } catch (error) {
                console.error("Greška pri učitavanju kategorija:", error);
            }
        };

        fetchKategorije();
    }, []);

    const handleSearch = (e) => {
        e.preventDefault();

        const text = e.target.search.value.trim();

        if (!text) return;

        if (isCms) {
            navigate(`/cms/vesti/pretraga?q=${text}`);
        } else {
            navigate(`/pretraga?q=${text}`);
        }
    };

    const handleLogout = () => {
        logout(navigate);
    };

    return (
        <Navbar
            bg={isCms ? "dark" : "primary"}
            variant="dark"
            expand="lg"
            fixed="top"
        >
            <Container>
                <Navbar.Brand as={Link} to="/">
                    RAF Novosti
                </Navbar.Brand>

                <Navbar.Toggle aria-controls="basic-navbar-nav" />

                <Navbar.Collapse id="basic-navbar-nav">
                    <Nav className="me-auto">

                        {!isCms ? (
                            <>
                                <Nav.Link as={Link} to="/">
                                    Početna
                                </Nav.Link>

                                <Nav.Link as={Link} to="/najcitanije">
                                    Najčitanije
                                </Nav.Link>
                                <NavDropdown
                                    title="Kategorije"
                                    id="kategorije-dropdown"
                                    menuVariant="light"
                                >
                                    {kategorije.map((kategorija) => (
                                        <NavDropdown.Item
                                            key={kategorija.id}
                                            as={Link}
                                            to={`/kategorija/${kategorija.id}`}
                                        >
                                            {kategorija.naziv}
                                        </NavDropdown.Item>
                                    ))}
                                </NavDropdown>

                                {loggedIn && (
                                    <Nav.Link as={Link} to="/cms/vesti">
                                        CMS Panel
                                    </Nav.Link>
                                )}
                            </>
                        ) : (
                            <>
                                <Nav.Link as={Link} to="/cms/kategorije">
                                    Kategorije
                                </Nav.Link>

                                <Nav.Link as={Link} to="/cms/vesti">
                                    Vesti
                                </Nav.Link>

                                {tip === "ADMIN" && (
                                    <Nav.Link as={Link} to="/cms/korisnici">
                                        Korisnici
                                    </Nav.Link>
                                )}
                            </>
                        )}
                    </Nav>

                    <Form className="d-flex me-3" onSubmit={handleSearch}>
                        <Form.Control
                            type="search"
                            name="search"
                            placeholder="Pretraga vesti"
                            className="me-2"
                        />

                        <Button
                            variant="outline-light"
                            type="submit"
                        >
                            Traži
                        </Button>
                    </Form>

                    {loggedIn ? (
                        <div className="d-flex align-items-center gap-2">
                            <span className="text-white">
                                {punoIme}
                            </span>

                            <Button
                                variant="danger"
                                onClick={handleLogout}
                            >
                                Logout
                            </Button>
                        </div>
                    ) : (
                        <Button
                            variant="success"
                            as={Link}
                            to="/login"
                        >
                            Login
                        </Button>
                    )}
                </Navbar.Collapse>
            </Container>
        </Navbar>
    );
};

export default NavigationBar;