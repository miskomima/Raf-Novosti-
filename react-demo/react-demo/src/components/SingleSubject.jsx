import React from 'react';
import { Card } from 'react-bootstrap';

//Props je objekat koji sadrži sve prosleđene vrednosti (properties)
const SingleSubject = (props) => {
    const { naslov, tekst } = props.subject;

    return (
        <Card className="subject-card">
            <Card.Body>
                <Card.Title>{naslov}</Card.Title>
                <Card.Subtitle className="mb-2 text-muted">Tekst:</Card.Subtitle>
                <Card.Text>{tekst}</Card.Text>
            </Card.Body>
        </Card>
    );
};

export default SingleSubject;