import React, { useEffect, useState } from "react";
import { Container, Table, Form, Button, Alert, Row, Col } from "react-bootstrap";
import _axios from "../axiosInstance";

const KorisniciPage = () => {
    const [korisnici, setKorisnici] = useState([]);
    const [poruka, setPoruka] = useState("");
    const [greska, setGreska] = useState("");
    const [editMode, setEditMode] = useState(false);
    const [editId, setEditId] = useState(null);

    const [forma, setForma] = useState({
        ime: "",
        prezime: "",
        email: "",
        lozinka: "",
        potvrdaLozinke: "",
        tip: "CREATOR",
        status: "AKTIVAN",
    });

    const fetchKorisnici = async () => {
        try {
            const response = await _axios.get("/api/korisnici");
            setKorisnici(response.data);
        } catch (error) {
            setGreska("Greška pri učitavanju korisnika.");
        }
    };

    useEffect(() => {
        fetchKorisnici();
    }, []);

    const handleChange = (e) => {
        setForma({
            ...forma,
            [e.target.name]: e.target.value,
        });
    };

    const resetForma = () => {
        setEditMode(false);
        setEditId(null);
        setForma({
            ime: "",
            prezime: "",
            email: "",
            lozinka: "",
            potvrdaLozinke: "",
            tip: "CREATOR",
            status: "AKTIVAN",
        });
    };

    const pokreniIzmenu = (korisnik) => {
        setPoruka("");
        setGreska("");
        setEditMode(true);
        setEditId(korisnik.id);

        setForma({
            ime: korisnik.ime,
            prezime: korisnik.prezime,
            email: korisnik.email,
            tip: korisnik.tip,
            status: korisnik.status,
            lozinka: "",
            potvrdaLozinke: "",
        });
    };

    const submitForma = async (e) => {
        e.preventDefault();
        setPoruka("");
        setGreska("");

        try {
            if (editMode) {
                await _axios.put(`/api/korisnici/${editId}`, {
                    ime: forma.ime,
                    prezime: forma.prezime,
                    email: forma.email,
                    tip: forma.tip,
                    status: forma.status,
                });

                setPoruka("Korisnik je uspešno izmenjen.");
            } else {
                if (forma.lozinka !== forma.potvrdaLozinke) {
                    setGreska("Lozinke se ne poklapaju.");
                    return;
                }

                await _axios.post("/api/korisnici", {
                    ime: forma.ime,
                    prezime: forma.prezime,
                    email: forma.email,
                    lozinka: forma.lozinka,
                    tip: forma.tip,
                    status: forma.status,
                });

                setPoruka("Korisnik je uspešno dodat.");
            }

            resetForma();
            fetchKorisnici();
        } catch (error) {
            console.log("STATUS:", error.response?.status);
            console.log("DATA:", error.response?.data);

            if (error.response?.status === 409) {
                setGreska("Korisnik sa ovim emailom već postoji.");
            } else if (error.response?.status === 400) {
                setGreska(error.response?.data || "Podaci nisu ispravni.");
            } else {
                setGreska("Došlo je do greške.");
            }
        }
    };

    const promeniStatus = async (id) => {
        setPoruka("");
        setGreska("");

        try {
            await _axios.put(`/api/korisnici/${id}/status`);
            setPoruka("Status korisnika je promenjen.");
            fetchKorisnici();
        } catch (error) {
            setGreska("Greška pri promeni statusa korisnika.");
        }
    };

    return (
        <Container className="mt-4">
            <h2 className="mb-4">Korisnici</h2>

            {poruka && <Alert variant="success">{poruka}</Alert>}
            {greska && <Alert variant="danger">{greska}</Alert>}

            <Form onSubmit={submitForma} className="mb-5">
                <h4>{editMode ? "Izmeni korisnika" : "Dodaj novog korisnika"}</h4>

                <Row>
                    <Col md={6}>
                        <Form.Group className="mb-3">
                            <Form.Label>Ime</Form.Label>
                            <Form.Control
                                type="text"
                                name="ime"
                                value={forma.ime}
                                onChange={handleChange}
                                required
                            />
                        </Form.Group>
                    </Col>

                    <Col md={6}>
                        <Form.Group className="mb-3">
                            <Form.Label>Prezime</Form.Label>
                            <Form.Control
                                type="text"
                                name="prezime"
                                value={forma.prezime}
                                onChange={handleChange}
                                required
                            />
                        </Form.Group>
                    </Col>
                </Row>

                <Form.Group className="mb-3">
                    <Form.Label>Email</Form.Label>
                    <Form.Control
                        type="email"
                        name="email"
                        value={forma.email}
                        onChange={handleChange}
                        required
                    />
                </Form.Group>

                {!editMode && (
                    <Row>
                        <Col md={6}>
                            <Form.Group className="mb-3">
                                <Form.Label>Lozinka</Form.Label>
                                <Form.Control
                                    type="password"
                                    name="lozinka"
                                    value={forma.lozinka}
                                    onChange={handleChange}
                                    required
                                />
                            </Form.Group>
                        </Col>

                        <Col md={6}>
                            <Form.Group className="mb-3">
                                <Form.Label>Potvrda lozinke</Form.Label>
                                <Form.Control
                                    type="password"
                                    name="potvrdaLozinke"
                                    value={forma.potvrdaLozinke}
                                    onChange={handleChange}
                                    required
                                />
                            </Form.Group>
                        </Col>
                    </Row>
                )}

                <Form.Group className="mb-3">
                    <Form.Label>Tip korisnika</Form.Label>
                    <Form.Select
                        name="tip"
                        value={forma.tip}
                        onChange={handleChange}
                    >
                        <option value="CREATOR">Creator</option>
                        <option value="ADMIN">Admin</option>
                    </Form.Select>
                </Form.Group>

                <Button type="submit" variant="primary">
                    {editMode ? "Sačuvaj izmene" : "Dodaj korisnika"}
                </Button>

                {editMode && (
                    <Button
                        type="button"
                        variant="secondary"
                        className="ms-2"
                        onClick={resetForma}
                    >
                        Otkaži izmenu
                    </Button>
                )}
            </Form>

            <h4>Lista korisnika</h4>

            <Table striped bordered hover responsive>
                <thead>
                <tr>
                    <th>Ime i prezime</th>
                    <th>Email</th>
                    <th>Tip</th>
                    <th>Status</th>
                    <th>Akcije</th>
                </tr>
                </thead>

                <tbody>
                {korisnici.map((k) => (
                    <tr key={k.id}>
                        <td>{k.ime} {k.prezime}</td>
                        <td>{k.email}</td>
                        <td>{k.tip}</td>
                        <td>{k.status}</td>
                        <td>
                            <Button
                                variant="info"
                                size="sm"
                                className="me-2"
                                onClick={() => pokreniIzmenu(k)}
                            >
                                Izmeni
                            </Button>

                            {k.tip === "CREATOR" ? (
                                <Button
                                    variant={k.status === "AKTIVAN" ? "warning" : "success"}
                                    size="sm"
                                    onClick={() => prom
                                        eniStatus(k.id)}
                                >
                                    {k.status === "AKTIVAN" ? "Deaktiviraj" : "Aktiviraj"}
                                </Button>
                            ) : (
                                <span className="text-muted">Nema aktivacije</span>
                            )}
                        </td>
                    </tr>
                ))}
                </tbody>
            </Table>
        </Container>
    );
};

export default KorisniciPage;