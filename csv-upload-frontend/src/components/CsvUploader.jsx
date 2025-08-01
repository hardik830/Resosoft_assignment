import React, { useState } from 'react';
import { uploadCsv } from '../api/uploadApi';

const CsvUploader = () => {
  const [file, setFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [result, setResult] = useState(null);

  const handleFileChange = (event) => {
    const selectedFile = event.target.files[0];
    if (selectedFile && selectedFile.type === 'text/csv') {
      setFile(selectedFile);
      setResult(null);
    } else if (selectedFile) {
      alert('Please select a CSV file');
      event.target.value = '';
    }
  };

  const handleUpload = async () => {
    if (!file) {
      alert('Please select a CSV file first');
      return;
    }

    setUploading(true);
    setResult(null);

    try {
      const response = await uploadCsv(file);
      setResult(response.data);
    } catch (error) {
      setResult({
        status: 'error',
        message: 'An unexpected error occurred'
      });
    } finally {
      setUploading(false);
    }
  };

  const renderResult = () => {
    if (!result) return null;

    if (result.status === 'success') {
      return (
        <div style={{ 
          marginTop: '20px', 
          padding: '15px', 
          backgroundColor: '#d4edda', 
          border: '1px solid #c3e6cb', 
          borderRadius: '5px',
          color: '#155724'
        }}>
          <h3>✅ Success!</h3>
          <p>CSV file uploaded and validated successfully.</p>
        </div>
      );
    } else if (result.status === 'error') {
      return (
        <div style={{ 
          marginTop: '20px', 
          padding: '15px', 
          backgroundColor: '#f8d7da', 
          border: '1px solid #f5c6cb', 
          borderRadius: '5px',
          color: '#721c24'
        }}>
          <h3>❌ Validation Errors</h3>
          {result.message && <p><strong>Error:</strong> {result.message}</p>}
          {result.errors && result.errors.length > 0 && (
            <div>
              <p><strong>Row-wise errors:</strong></p>
              <ul style={{ marginTop: '10px' }}>
                {result.errors.map((error, index) => (
                  <li key={index} style={{ marginBottom: '5px' }}>
                    <strong>Row {error.row}:</strong> {error.message}
                  </li>
                ))}
              </ul>
            </div>
          )}
        </div>
      );
    }
  };

  return (
    <div style={{ 
      maxWidth: '600px', 
      margin: '50px auto', 
      padding: '30px', 
      border: '1px solid #ddd', 
      borderRadius: '10px',
      fontFamily: 'Arial, sans-serif'
    }}>
      <h1 style={{ textAlign: 'center', color: '#333', marginBottom: '30px' }}>
        CSV Upload & Validation
      </h1>
      
      <div style={{ marginBottom: '20px' }}>
        <label htmlFor="csvFile" style={{ 
          display: 'block', 
          marginBottom: '10px', 
          fontWeight: 'bold',
          color: '#555'
        }}>
          Select CSV File:
        </label>
        <input
          id="csvFile"
          type="file"
          accept=".csv"
          onChange={handleFileChange}
          style={{ 
            width: '100%', 
            padding: '10px', 
            border: '1px solid #ccc', 
            borderRadius: '5px',
            fontSize: '16px'
          }}
        />
      </div>

      {file && (
        <div style={{ 
          marginBottom: '20px', 
          padding: '10px', 
          backgroundColor: '#f8f9fa', 
          border: '1px solid #dee2e6', 
          borderRadius: '5px'
        }}>
          <p><strong>Selected file:</strong> {file.name}</p>
          <p><strong>Size:</strong> {(file.size / 1024).toFixed(2)} KB</p>
        </div>
      )}

      <button
        onClick={handleUpload}
        disabled={!file || uploading}
        style={{
          width: '100%',
          padding: '12px',
          backgroundColor: uploading ? '#6c757d' : '#007bff',
          color: 'white',
          border: 'none',
          borderRadius: '5px',
          fontSize: '16px',
          fontWeight: 'bold',
          cursor: uploading ? 'not-allowed' : 'pointer',
          transition: 'background-color 0.3s'
        }}
      >
        {uploading ? 'Uploading...' : 'Upload & Validate CSV'}
      </button>

      {renderResult()}

      <div style={{ 
        marginTop: '30px', 
        padding: '15px', 
        backgroundColor: '#e9ecef', 
        borderRadius: '5px',
        fontSize: '14px',
        color: '#6c757d'
      }}>
        <h4 style={{ marginTop: '0', color: '#495057' }}>CSV Format Requirements:</h4>
        <ul style={{ marginBottom: '0' }}>
          <li>First row must contain headers: <strong>Name</strong> and <strong>DateOfBirth</strong></li>
          <li>Name field cannot be empty</li>
          <li>DateOfBirth must be in <strong>yyyy-MM-dd</strong> format (e.g., 1990-01-01)</li>
        </ul>
      </div>
    </div>
  );
};

export default CsvUploader;
