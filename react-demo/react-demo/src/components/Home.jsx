import React, { useEffect, useState } from "react";
import { Container, Row, Col, Card, Alert } from "react-bootstrap";
import { Link, useLocation, useParams } from "react-router-dom";
import _axios from "../axiosInstance";
import TopReakcije from "../components/TopReakcije";

const Home = () => {
    const location = useLocation();
    const { id, naziv } = useParams();

    const [vesti, setVesti] = useState([]);
    const [kategorije, setKategorije] = useState([]);
    const [greska, setGreska] = useState("");

    const queryParams = new URLSearchParams(location.search);
    const q = queryParams.get("q");

    const shortText = (text) =>
        text && text.length > 120 ? text.slice(0, 120) + "..." : text;

    const getTitle = () => {
        if (location.pathname === "/najcitanije") return "Najčitanije vesti";
        if (location.pathname.startsWith("/kategorija/")) {
            const kat = kategorije.find((k) => String(k.id) === String(id));
            return kat ? `Kategorija: ${kat.naziv}` : "Vesti iz kategorije";
        }
        if (location.pathname.startsWith("/tag/")) {
            return `Vesti sa tagom: ${naziv}`;
        }
        if (location.pathname === "/pretraga") return `Rezultati pretrage: ${q}`;
        return "Najnovije vesti";
    };

    const fetchKategorije = async () => {
        try {
            const response = await _axios.get("/api/kategorije");
            setKategorije(response.data);
        } catch (error) {
            console.error("Greška pri učitavanju kategorija:", error);
        }
    };

    const fetchVesti = async () => {
        setGreska("");

        try {
            let response;

            if (location.pathname === "/najcitanije") {
                response = await _axios.get("/api/vesti/top");
            } else if (location.pathname === "/pretraga" && q) {
                response = await _axios.get(`/api/vesti/search?q=${encodeURIComponent(q)}&page=1&size=10`);
            }else if (location.pathname.startsWith("/tag/")) {
                response = await _axios.get(`/api/vesti/tag/${encodeURIComponent(naziv)}?page=1&size=10`);
            }
            else {
                response = await _axios.get("/api/vesti?page=1&size=100");
            }

            const data = Array.isArray(response.data)
                ? response.data
                : response.data.content || response.data.data || [];

            if (location.pathname.startsWith("/kategorija/")) {
                setVesti(data.filter((v) => String(v.kategorijaId) === String(id)));
            } else if (location.pathname === "/") {
                setVesti(data.slice(0, 10));
            } else {
                setVesti(data);
            }
        } catch (error) {
            setGreska("Greška pri učitavanju vesti.");
        }
    };

    useEffect(() => {
        fetchKategorije();
    }, []);

    useEffect(() => {
        fetchVesti();
    }, [location.pathname, location.search, id,naziv]);

    const nazivKategorije = (kategorijaId) => {
        const kategorija = kategorije.find((k) => k.id === kategorijaId);
        return kategorija ? kategorija.naziv : "";
    };

    return (
        <Container className="mt-4">
            <h2 className="mb-4">{getTitle()}</h2>

            {greska && <Alert variant="danger">{greska}</Alert>}

            {vesti.length === 0 && !greska && (
                <Alert variant="info">Nema vesti za prikaz.</Alert>
            )}

            <Row>
                <Col md={9}>
                    <Row>
                        {vesti.map((vest) => (
                            <Col md={6} lg={4} key={vest.id} className="mb-4">
                                <Card className="h-100">
                                    <Card.Body>
                                        <Card.Title>
                                            <Link to={`/vesti/${vest.id}`}>
                                                {vest.naslov}
                                            </Link>
                                        </Card.Title>

                                        <Card.Subtitle className="mb-2 text-muted">
                                            {nazivKategorije(vest.kategorijaId)}
                                        </Card.Subtitle>

                                        <Card.Text>
                                            {shortText(vest.tekst)}
                                        </Card.Text>

                                        <small className="text-muted">
                                            {vest.datumObjave}
                                        </small>
                                    </Card.Body>
                                </Card>
                            </Col>
                        ))}
                    </Row>
                </Col>

                <Col md={3}>
                    <TopReakcije />
                </Col>
            </Row>
        </Container>
    );
};

export default Home;