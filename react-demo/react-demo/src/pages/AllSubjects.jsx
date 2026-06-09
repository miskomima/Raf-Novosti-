import React, { useEffect, useState } from "react";
import { Container, Table, Form, Button, Alert, Row, Col } from "react-bootstrap";
import { Link, useLocation } from "react-router-dom";
import _axios from "../axiosInstance";

const AllSubjects = () => {
    const location = useLocation();
    const params = new URLSearchParams(location.search);
    const q = params.get("q");

    const korisnik = JSON.parse(localStorage.getItem("korisnik"));
    const korisnikId = korisnik?.id;
    const tip = korisnik?.tip;

    const [vesti, setVesti] = useState([]);
    const [kategorije, setKategorije] = useState([]);
    const [poruka, setPoruka] = useState("");
    const [greska, setGreska] = useState("");

    const [editMode, setEditMode] = useState(false);
    const [editId, setEditId] = useState(null);

    const [forma, setForma] = useState({
        naslov: "",
        tekst: "",
        kategorijaId: "",
        tagovi: "",
    });

    const shortText = (text) =>
        text && text.length > 60 ? text.slice(0, 60) + "..." : text;
    const fetchVesti = async () => {
        try {
            const params = new URLSearchParams(location.search);
            const kategorijaId = params.get("kategorijaId");
            const q = params.get("q");

            let response;

            if (q) {
                response = await _axios.get(`/api/vesti/search?q=${encodeURIComponent(q)}&page=1&size=100`);
            } else {
                response = await _axios.get("/api/vesti?page=1&size=100");
            }

            const data = Array.isArray(response.data)
                ? response.data
                : response.data.content || response.data.data || [];

            if (kategorijaId) {
                setVesti(data.filter((v) => String(v.kategorijaId) === String(kategorijaId)));
            } else {
                setVesti(data);
            }
        } catch (error) {
            setGreska("Greška pri učitavanju vesti.");
        }
    };

    const fetchKategorije = async () => {
        try {
            const response = await _axios.get("/api/kategorije");
            setKategorije(response.data);
        } catch (error) {
            setGreska("Greška pri učitavanju kategorija.");
        }
    };

    useEffect(() => {
        fetchVesti();
        fetchKategorije();
    }, [location.search]);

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
            naslov: "",
            tekst: "",
            kategorijaId: "",
            tagovi: "",
        });
    };

    const pokreniIzmenu = (vest) => {
        setPoruka("");
        setGreska("");

        if (tip !== "ADMIN" && vest.autorId !== korisnikId) {
            setGreska("Samo administrator ili autor vesti može da izmeni ovu vest.");
            return;
        }

        setEditMode(true);
        setEditId(vest.id);

        setForma({
            naslov: vest.naslov || "",
            tekst: vest.tekst || "",
            kategorijaId: vest.kategorijaId || "",
            tagovi: vest.tagovi ? vest.tagovi.map((t) => t.naziv).join(" ") : "",
        });
    };

    const submitForma = async (e) => {
        e.preventDefault();
        setPoruka("");
        setGreska("");

        try {
            const body = {
                naslov: forma.naslov,
                tekst: forma.tekst,
                kategorijaId: Number(forma.kategorijaId),
                autorId: korisnikId,
                tagovi: forma.tagovi
                    .split(" ")
                    .map((t) => t.trim())
                    .filter((t) => t.length > 0),
            };

            if (editMode) {
                await _axios.put(`/api/vesti/${editId}`, body);
                setPoruka("Vest je uspešno izmenjena.");
            } else {
                await _axios.post("/api/vesti", body);
                setPoruka("Vest je uspešno dodata.");
            }

            resetForma();
            fetchVesti();
        } catch (error) {
            console.log("STATUS:", error.response?.status);
            console.log("DATA:", error.response?.data);
            setGreska(error.response?.data || "Došlo je do greške pri čuvanju vesti.");
        }
    };

    const obrisiVest = async (vest) => {
        setPoruka("");
        setGreska("");

        if (tip !== "ADMIN" && vest.autorId !== korisnikId) {
            setGreska("Samo administrator ili autor vesti može da obriše ovu vest.");
            return;
        }

        const potvrda = window.confirm("Da li ste sigurni da želite da obrišete vest?");
        if (!potvrda) return;

        try {
            await _axios.delete(`/api/vesti/${vest.id}`);
            setPoruka("Vest je uspešno obrisana.");
            fetchVesti();
        } catch (error) {
            setGreska(error.response?.data || "Došlo je do greške pri brisanju vesti.");
        }
    };

    const nazivKategorije = (id) => {
        const kategorija = kategorije.find((k) => k.id === id);
        return kategorija ? kategorija.naziv : id;
    };

    return (
        <Container className="mt-4">
            <h2 className="mb-4">Vesti</h2>
            {q && (
                <Alert variant="info">
                    Rezultati pretrage za: <strong>{q}</strong>
                </Alert>
            )}

            {poruka && <Alert variant="success">{poruka}</Alert>}
            {greska && <Alert variant="danger">{greska}</Alert>}

            <Form onSubmit={submitForma} className="mb-5">
                <h4>{editMode ? "Izmeni vest" : "Dodaj novu vest"}</h4>

                <Form.Group className="mb-3">
                    <Form.Label>Naslov vesti</Form.Label>
                    <Form.Control
                        type="text"
                        name="naslov"
                        value={forma.naslov}
                        onChange={handleChange}
                        required
                    />
                </Form.Group>

                <Form.Group className="mb-3">
                    <Form.Label>Kategorija</Form.Label>
                    <Form.Select
                        name="kategorijaId"
                        value={forma.kategorijaId}
                        onChange={handleChange}
                        required
                    >
                        <option value="">Izaberi kategoriju</option>
                        {kategorije.map((k) => (
                            <option key={k.id} value={k.id}>
                                {k.naziv}
                            </option>
                        ))}
                    </Form.Select>
                </Form.Group>

                <Form.Group className="mb-3">
                    <Form.Label>Tekst vesti</Form.Label>
                    <Form.Control
                        as="textarea"
                        rows={5}
                        name="tekst"
                        value={forma.tekst}
                        onChange={handleChange}
                        required
                    />
                </Form.Group>

                <Form.Group className="mb-3">
                    <Form.Label>Tagovi</Form.Label>
                    <Form.Control
                        type="text"
                        name="tagovi"
                        placeholder="npr. sport tenis novak"
                        value={forma.tagovi}
                        onChange={handleChange}
                    />
                </Form.Group>

                <Button type="submit" variant="primary">
                    {editMode ? "Sačuvaj izmene" : "Dodaj vest"}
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

            <h4>Lista vesti</h4>

            <Table striped bordered hover responsive>
                <thead>
                <tr>
                    <th>Naslov</th>
                    <th>Kategorija</th>
                    <th>Autor</th>
                    <th>Datum objave</th>
                    <th>Tekst</th>
                    <th>Akcije</th>
                </tr>
                </thead>

                <tbody>
                {vesti.map((vest) => (
                    <tr key={vest.id}>
                        <td>
                            <Link to={`/vesti/${vest.id}`}>
                                {vest.naslov}
                            </Link>
                        </td>
                        <td>{nazivKategorije(vest.kategorijaId)}</td>
                        <td>{vest.autorIme || vest.autor || vest.autorId}</td>
                        <td>{vest.datumObjave}</td>
                        <td>{shortText(vest.tekst)}</td>
                        <td>
                            {(tip === "ADMIN" || vest.autorId === korisnikId) ? (
                                <>
                                    <Button
                                        variant="info"
                                        size="sm"
                                        className="me-2"
                                        onClick={() => pokreniIzmenu(vest)}
                                    >
                                        Izmeni
                                    </Button>

                                    <Button
                                        variant="danger"
                                        size="sm"
                                        onClick={() => obrisiVest(vest)}
                                    >
                                        Obriši
                                    </Button>
                                </>
                            ) : (
                                <span className="text-muted">Nema dozvole</span>
                            )}
                        </td>
                    </tr>
                ))}
                </tbody>
            </Table>
        </Container>
    );
};

export default AllSubjects;