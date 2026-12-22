import '../Styles/Form.css';
import Card from '../Components/Card';
import { useState } from 'react';

export default function Form() {


    const handleBlur = (event) =>{
        try{
            fetch("/api/userdata", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    fieldName: event.target.name,
                    fieldValue: event.target.value})
            }).then((response) =>{
                if(response.ok){
                    return response.text();
                }                               
            }).then((textData) =>{
                console.log(textData);
            })
        }catch(ex){

        }
    }

    const [pdfUrl, setPdfUrl] = useState(null);
    const [isLoading, setIsLoading] = useState(false);

    const handleresult = async () => {
    setIsLoading(true);
    try {
        const response = await fetch("/api/result", { method: "POST" });
        if (!response.ok) throw new Error("Fehler bei der PDF-Generierung");

        const pdfBlob = await response.blob();
        const url = URL.createObjectURL(pdfBlob);
        setPdfUrl(url);
    } catch (ex) {
        console.error(ex);
    } finally {
        setIsLoading(false);
    }
    };

    return (
        <>
            <fieldset>
                <h1>JobForge die JobSchmiede</h1>
                <span>Erstelle jetzt deine individuelle Bewerbungsanschreiben</span>
            </fieldset>               
            <fieldset className="form-fieldset">
                <h2>1. Deine Unterlagen</h2>
                <div className="card-grid">
                    <Card 
                    cardTitle="Anschreiben" 
                    fileName="anschreiben" />

                    <Card 
                    cardTitle="Lebenslauf" 
                    fileName="lebenslauf" />

                    <Card 
                    cardTitle="Zertifikate/Zeugnisse" 
                    fileName="Zertifikate" 
                    multipleFiles={true} />

                    <Card 
                    cardTitle="Deine Skills" 
                    fileName="skills" />
                </div>                
            </fieldset>
            <fieldset className="form-fieldset">
                <h2>2. Die Stellenausschreibung</h2>
                <textarea
                name="jobDescription"
                placeholder="Füge hier die Stellenausschreibung ein"
                onBlur={handleBlur}></textarea>

            </fieldset>
            <fieldset className="form-fieldset">
                <h2>3. Deine Wünsche (optional)</h2>
                <textarea
                name="userWishes"
                placeholder="Füge hier deine Wünsche ein"
                onBlur={handleBlur}></textarea>
            </fieldset>
            <button
            style={{
                display: "block",
                width: "fit-content", // Passt sich automatisch an die Textlänge an (oder z. B. "240px")
                padding: "0 24px",
                height: "50px",
                margin: "50px auto"
            }}
            className="submit-button"
            onClick={handleresult}
            >
            Erstelle dein Anschreiben
            </button>
            
            {/* Lade-Hinweis während Gemini + OpenPDF arbeiten */}
            {isLoading && (
            <p style={{ marginTop: "20px", fontWeight: "bold" }}>
                Anschreiben wird generiert... bitte kurz warten.
            </p>
            )}

            {/* Sobald pdfUrl gesetzt ist, erscheint hier die Live-PDF-Vorschau */}
            {pdfUrl && (
            <div style={{ marginTop: "30px" }}>
                <h2>Dein fertiges Anschreiben</h2>
                <iframe
                src={pdfUrl}
                title="Anschreiben Vorschau"
                style={{
                    width: "100%",
                    height: "800px",
                    border: "1px solid #ccc",
                    borderRadius: "8px",
                }}
                />
            </div>
            )}
        </>      
    )
}
