import React, { useEffect, useState } from "react";
import { Card, ListGroup, Alert } from "react-bootstrap";
import { Link } from "react-router-dom";
import _axios from "../axiosInstance";

const TopReakcije = () => {
    const [vesti, setVesti] = useState([]);

    useEffect(() => {
        const fetchTopReakcije = async () => {
            try {
                const response = await _axios.get("/api/vesti/top-reakcije");
                setVesti(response.data);
            } catch (error) {
                console.error("Greška pri učitavanju vesti sa najviše reakcija:", error);
            }
        };

        fetchTopReakcije();
    }, []);

    return (
        <Card>
            <Card.Body>
                <Card.Title>Najviše reakcija</Card.Title>

                {vesti.length === 0 ? (
                    <Alert variant="info">Nema reakcija.</Alert>
                ) : (
                    <ListGroup variant="flush">
                        {vesti.map((vest) => (
                            <ListGroup.Item key={vest.id}>
                                <Link to={`/vesti/${vest.id}`}>
                                    {vest.naslov}
                                </Link>
                            </ListGroup.Item>
                        ))}
                    </ListGroup>
                )}
            </Card.Body>
        </Card>
    );
};

export default TopReakcije;