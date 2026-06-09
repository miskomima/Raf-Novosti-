import React, { useEffect, useState } from "react";
import { Container, Table, Form, Button, Alert, Row, Col } from "react-bootstrap";
import { Link } from "react-router-dom";
import _axios from "../axiosInstance";

const KategorijePage = () => {
    const [kategorije, setKategorije] = useState([]);
    const [poruka, setPoruka] = useState("");
    const [greska, setGreska] = useState("");

    const [editMode, setEditMode] = useState(false);
    const [editId, setEditId] = useState(null);

    const [forma, setForma] = useState({
        naziv: "",
        opis: "",
    });

    const fetchKategorije = async () => {
        try {
            const response = await _axios.get("/api/kategorije");
            setKategorije(response.data);
        } catch (error) {
            setGreska("Greška pri učitavanju kategorija.");
        }
    };

    useEffect(() => {
        fetchKategorije();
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
            naziv: "",
            opis: "",
        });
    };

    const pokreniIzmenu = (kategorija) => {
        setPoruka("");
        setGreska("");
        setEditMode(true);
        setEditId(kategorija.id);

        setForma({
            naziv: kategorija.naziv,
            opis: kategorija.opis,
        });
    };

    const submitForma = async (e) => {
        e.preventDefault();
        setPoruka("");
        setGreska("");

        try {
            if (editMode) {
                await _axios.put(`/api/kategorije/${editId}`, {
                    naziv: forma.naziv,
                    opis: forma.opis,
                });

                setPoruka("Kategorija je uspešno izmenjena.");
            } else {
                await _axios.post("/api/kategorije", {
                    naziv: forma.naziv,
                    opis: forma.opis,
                });

                setPoruka("Kategorija je uspešno dodata.");
            }

            resetForma();
            fetchKategorije();
        } catch (error) {
            setGreska(error.response?.data || "Došlo je do greške.");
        }
    };

    const obrisiKategoriju = async (id) => {
        setPoruka("");
        setGreska("");

        const potvrda = window.confirm("Da li ste sigurni da želite da obrišete kategoriju?");
        if (!potvrda) return;

        try {
            await _axios.delete(`/api/kategorije/${id}`);
            setPoruka("Kategorija je uspešno obrisana.");
            fetchKategorije();
        } catch (error) {
            setGreska(error.response?.data || "Brisanje kategorije nije dozvoljeno.");
        }
    };

    return (
        <Container className="mt-4">
            <h2 className="mb-4">Kategorije</h2>

            {poruka && <Alert variant="success">{poruka}</Alert>}
            {greska && <Alert variant="danger">{greska}</Alert>}

            <Form onSubmit={submitForma} className="mb-5">
                <h4>{editMode ? "Izmeni kategoriju" : "Dodaj novu kategoriju"}</h4>

                <Row>
                    <Col md={6}>
                        <Form.Group className="mb-3">
                            <Form.Label>Ime kategorije</Form.Label>
                            <Form.Control
                                type="text"
                                name="naziv"
                                value={forma.naziv}
                                onChange={handleChange}
                                required
                            />
                        </Form.Group>
                    </Col>

                    <Col md={6}>
                        <Form.Group className="mb-3">
                            <Form.Label>Opis</Form.Label>
                            <Form.Control
                                type="text"
                                name="opis"
                                value={forma.opis}
                                onChange={handleChange}
                                required
                            />
                        </Form.Group>
                    </Col>
                </Row>

                <Button type="submit" variant="primary">
                    {editMode ? "Sačuvaj izmene" : "Dodaj kategoriju"}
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

            <h4>Lista kategorija</h4>

            <Table striped bordered hover responsive>
                <thead>
                <tr>
                    <th>Ime</th>
                    <th>Opis</th>
                    <th>Akcije</th>
                </tr>
                </thead>

                <tbody>
                {kategorije.map((kategorija) => (
                    <tr key={kategorija.id}>
                        <td>
                            <Link to={`/cms/vesti?kategorijaId=${kategorija.id}`}>
                                {kategorija.naziv}
                            </Link>
                        </td>
                        <td>{kategorija.opis}</td>
                        <td>
                            <Button
                                variant="info"
                                size="sm"
                                className="me-2"
                                onClick={() => pokreniIzmenu(kategorija)}
                            >
                                Izmeni
                            </Button>

                            <Button
                                variant="danger"
                                size="sm"
                                onClick={() => obrisiKategoriju(kategorija.id)}
                            >
                                Obriši
                            </Button>
                        </td>
                    </tr>
                ))}
                </tbody>
            </Table>
        </Container>
    );
};

export default KategorijePage;