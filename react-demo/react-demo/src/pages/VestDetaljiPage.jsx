import React, { useEffect, useState } from "react";
import { Container, Card, Badge, Alert, Form, Button, Row, Col } from "react-bootstrap";
import { Link, useParams } from "react-router-dom";
import _axios from "../axiosInstance";
import TopReakcije from "../components/TopReakcije";

const VestDetaljiPage = () => {
    const { id } = useParams();

    const [vest, setVest] = useState(null);
    const [greska, setGreska] = useState("");

    const [komentari, setKomentari] = useState([]);
    const [imeAutora, setImeAutora] = useState("");
    const [tekstKomentara, setTekstKomentara] = useState("");
    const [poruka, setPoruka] = useState("");
    const [procitajJos, setProcitajJos] = useState([]);

    const [reakcijeVest, setReakcijeVest] = useState({ like: 0, dislike: 0 });
    const [mojaReakcijaVest, setMojaReakcijaVest] = useState("");
    const [reakcijeKomentara, setReakcijeKomentara] = useState({});
    const [mojeReakcijeKomentara, setMojeReakcijeKomentara] = useState({});

    const getSessionId = () => {
        let sessionId = localStorage.getItem("publicSessionId");

        if (!sessionId) {
            sessionId = crypto.randomUUID();
            localStorage.setItem("publicSessionId", sessionId);
        }

        return sessionId;
    };

    const fetchReakcijeKomentara = async (komentariLista) => {
        const sessionId = getSessionId();

        const counts = {};
        const moje = {};

        for (const komentar of komentariLista) {
            const countResponse = await _axios.get(`/api/reakcije/komentar/${komentar.id}/count`);
            counts[komentar.id] = countResponse.data;

            const userResponse = await _axios.get(`/api/reakcije/komentar/${komentar.id}/user?sessionId=${sessionId}`);
            moje[komentar.id] = userResponse.data.tip;
        }

        setReakcijeKomentara(counts);
        setMojeReakcijeKomentara(moje);
    };

    const fetchKomentari = async () => {
        try {
            const response = await _axios.get(`/api/komentari/vest/${id}`);
            setKomentari(response.data);
            fetchReakcijeKomentara(response.data);
        } catch (error) {
            console.error("Greška pri učitavanju komentara:", error);
        }
    };

    const reagujNaKomentar = async (komentarId, tip) => {
        const sessionId = getSessionId();

        await _axios.post(
            `/api/reakcije/komentar/${komentarId}?tip=${tip}&sessionId=${sessionId}`
        );

        fetchKomentari();
    };

    const fetchProcitajJos = async (tagovi, trenutnaVestId) => {
        if (!tagovi || tagovi.length === 0) return;

        try {
            let povezane = [];

            for (const tag of tagovi) {
                const response = await _axios.get(
                    `/api/vesti/tag/${encodeURIComponent(tag.naziv)}?page=1&size=10`
                );

                const data = Array.isArray(response.data)
                    ? response.data
                    : response.data.content || response.data.data || [];

                povezane = [...povezane, ...data];
            }

            const bezTrenutne = povezane.filter(
                (v) => Number(v.id) !== Number(trenutnaVestId)
            );

            const jedinstvene = Array.from(
                new Map(bezTrenutne.map((v) => [v.id, v])).values()
            );

            setProcitajJos(jedinstvene.slice(0, 3));
        } catch (error) {
            console.error("Greška pri učitavanju povezanih vesti:", error);
        }
    };

    const dodajKomentar = async (e) => {
        e.preventDefault();
        setPoruka("");
        setGreska("");

        try {
            await _axios.post("/api/komentari", {
                imeAutora: imeAutora,
                tekst: tekstKomentara,
                vestId: Number(id),
            });

            setImeAutora("");
            setTekstKomentara("");
            setPoruka("Komentar je uspešno dodat.");
            fetchKomentari();
        } catch (error) {
            setGreska("Greška pri dodavanju komentara.");
        }
    };

    const fetchReakcijeVest = async () => {
        const sessionId = getSessionId();

        const countResponse = await _axios.get(`/api/reakcije/vest/${id}/count`);
        setReakcijeVest(countResponse.data);

        const userResponse = await _axios.get(`/api/reakcije/vest/${id}/user?sessionId=${sessionId}`);
        setMojaReakcijaVest(userResponse.data.tip);
    };

    const reagujNaVest = async (tip) => {
        const sessionId = getSessionId();

        await _axios.post(`/api/reakcije/vest/${id}?tip=${tip}&sessionId=${sessionId}`);

        fetchReakcijeVest();
    };

    useEffect(() => {
        const fetchVest = async () => {
            try {
                const response = await _axios.get(`/api/vesti/${id}`);
                setVest(response.data);

                fetchProcitajJos(response.data.tagovi, response.data.id);

                const sessionId = getSessionId();
                await _axios.post(`/api/vesti/${id}/poseta?sessionId=${sessionId}`);

                fetchKomentari();
                fetchReakcijeVest();
            } catch (error) {
                setGreska("Greška pri učitavanju vesti.");
            }
        };

        fetchVest();
    }, [id]);

    if (greska) {
        return (
            <Container className="mt-4">
                <Alert variant="danger">{greska}</Alert>
            </Container>
        );
    }

    if (!vest) {
        return (
            <Container className="mt-4">
                <Alert variant="info">Učitavanje vesti...</Alert>
            </Container>
        );
    }

    return (
        <Container className="mt-4">
            <Row>
                <Col md={9}>
                    <Card>
                        <Card.Body>
                            <Card.Title as="h2">{vest.naslov}</Card.Title>

                            <Card.Subtitle className="mb-3 text-muted">
                                Datum objave: {vest.datumObjave}
                            </Card.Subtitle>
                            <Card.Subtitle className="mb-3 text-muted">
                                Autor: {vest.imeAutora} {vest.prezimeAutora}
                            </Card.Subtitle>

                            <Card.Subtitle className="mb-3 text-muted">
                                Broj poseta: {vest.brojPoseta}
                            </Card.Subtitle>

                            <Card.Text style={{ whiteSpace: "pre-line" }}>
                                {vest.tekst}
                            </Card.Text>

                            <div className="mt-4">
                                <Button
                                    variant={mojaReakcijaVest === "LIKE" ? "success" : "outline-success"}
                                    className="me-2"
                                    onClick={() => reagujNaVest("LIKE")}
                                >
                                    Like ({reakcijeVest.like})
                                </Button>

                                <Button
                                    variant={mojaReakcijaVest === "DISLIKE" ? "danger" : "outline-danger"}
                                    onClick={() => reagujNaVest("DISLIKE")}
                                >
                                    Dislike ({reakcijeVest.dislike})
                                </Button>
                            </div>

                            {vest.tagovi && vest.tagovi.length > 0 && (
                                <div className="mt-4">
                                    <strong>Tagovi: </strong>

                                    {vest.tagovi.map((tag) => (
                                        <Badge
                                            key={tag.id || tag.naziv}
                                            bg="secondary"
                                            className="me-2"
                                            as={Link}
                                            to={`/tag/${tag.naziv}`}
                                            style={{ textDecoration: "none" }}
                                        >
                                            {tag.naziv}
                                        </Badge>
                                    ))}
                                </div>
                            )}
                        </Card.Body>
                    </Card>

                    {poruka && <Alert variant="success" className="mt-3">{poruka}</Alert>}

                    <Card className="mt-4">
                        <Card.Body>
                            <Card.Title>Dodaj komentar</Card.Title>

                            <Form onSubmit={dodajKomentar}>
                                <Form.Group className="mb-3">
                                    <Form.Label>Ime autora</Form.Label>
                                    <Form.Control
                                        type="text"
                                        value={imeAutora}
                                        onChange={(e) => setImeAutora(e.target.value)}
                                        required
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Label>Tekst komentara</Form.Label>
                                    <Form.Control
                                        as="textarea"
                                        rows={3}
                                        value={tekstKomentara}
                                        onChange={(e) => setTekstKomentara(e.target.value)}
                                        required
                                    />
                                </Form.Group>

                                <Button type="submit" variant="primary">
                                    Dodaj komentar
                                </Button>
                            </Form>
                        </Card.Body>
                    </Card>

                    <Card className="mt-4">
                        <Card.Body>
                            <Card.Title>Komentari</Card.Title>

                            {komentari.length === 0 && (
                                <Alert variant="info">Još uvek nema komentara.</Alert>
                            )}

                            {komentari.map((komentar) => (
                                <Card key={komentar.id} className="mb-3">
                                    <Card.Body>
                                        <Card.Subtitle className="mb-2 text-muted">
                                            {komentar.imeAutora} — {komentar.datum}
                                        </Card.Subtitle>

                                        <Card.Text>
                                            {komentar.tekst}
                                        </Card.Text>

                                        <div className="mt-2">
                                            <Button
                                                size="sm"
                                                variant={mojeReakcijeKomentara[komentar.id] === "LIKE" ? "success" : "outline-success"}
                                                className="me-2"
                                                onClick={() => reagujNaKomentar(komentar.id, "LIKE")}
                                            >
                                                Like ({reakcijeKomentara[komentar.id]?.like || 0})
                                            </Button>

                                            <Button
                                                size="sm"
                                                variant={mojeReakcijeKomentara[komentar.id] === "DISLIKE" ? "danger" : "outline-danger"}
                                                onClick={() => reagujNaKomentar(komentar.id, "DISLIKE")}
                                            >
                                                Dislike ({reakcijeKomentara[komentar.id]?.dislike || 0})
                                            </Button>
                                        </div>
                                    </Card.Body>
                                </Card>
                            ))}
                        </Card.Body>
                    </Card>

                    {procitajJos.length > 0 && (
                        <Card className="mt-4">
                            <Card.Body>
                                <Card.Title>Pročitaj još...</Card.Title>

                                {procitajJos.map((povezanaVest) => (
                                    <div key={povezanaVest.id} className="mb-2">
                                        <Link to={`/vesti/${povezanaVest.id}`}>
                                            {povezanaVest.naslov}
                                        </Link>
                                    </div>
                                ))}
                            </Card.Body>
                        </Card>
                    )}
                </Col>

                <Col md={3}>
                    <TopReakcije />
                </Col>
            </Row>
        </Container>
    );
};

export default VestDetaljiPage;