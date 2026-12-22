import { useState } from 'react';
import './Card.css';

export default function Card({
    

    cardTitle,    
    multipleFiles,
    fileName,
}) {
    const [cardContentText, setcardContentText] = useState("Click oder Drag&Drop \n zum Hochladen");
    const cardContentTextStateLoading = "Lade..."
    const cardContentTextStateSuccess = "Daten geladen"
    const cardContentTextStateError = "Beim Laden ist ein Fehler Aufgetreten:"


    const [uploadState, setuploadState] = useState("");

    const handleChange = (event) => {
        const files = Array.from(event.target.files);
        handleFileChange(files)
        event.target.value = "";
    }

    const handleDrag = (event) =>{
        event.preventDefault();        
    }
    const handleDrop = (event) =>{
        event.preventDefault();
        const files = Array.from(event.dataTransfer.files);
        handleFileChange(files);
        event.target.value = "";
    }

    const handleFileChange = (files) => {
        

        //zum senden vorbereiten
        let formFiles = new FormData();
        for(const file of files){
            formFiles.append("data", file); 
        }

        // Senden an backend zur weiteren Validierung
        try{
            setcardContentText(cardContentTextStateLoading)
            fetch("/api/upload", {
                method: "POST",
                body: formFiles
            }).then((response) =>{
                if(!response.ok){
                    //console.log(response.status);
                }
                return response.text();               
            }).then((textData) => {
                if(textData.includes("success")){
                    setuploadState("success");
                    setcardContentText(cardContentTextStateSuccess)
                    // TODO handle x button
                }
                if(textData.includes("error")){
                    setuploadState("error");
                    setcardContentText(cardContentTextStateError + "\n" +  textData.replace("error: ", ""))
                }
                //console.log(textData);                
            }).catch((ex) => {
                console.log(ex);
            })
        }catch (ex){
            console.log(ex)
        }
    }
    
    

    return(
        <div className={"card " + uploadState}>
            <div className="card-icon">
                <h3>{cardTitle}</h3>                
            </div>
            <div className="card-content">
                <p>{cardContentText}</p>                
            </div>
            <input 
                type="file" 
                multiple={multipleFiles} 
                id={fileName} 
                name={fileName} 
                accept=".pdf,.doc,.docx"
                onChange={handleChange}
                onDragOver={handleDrag}
                onDrop={handleDrop}
            />
        </div>
    )
}