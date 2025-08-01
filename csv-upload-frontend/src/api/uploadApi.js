const API_BASE_URL = 'http://localhost:8080/api';

export const uploadCsv = async (file) => {
  const formData = new FormData();
  formData.append('file', file);

  try {
    const response = await fetch(`${API_BASE_URL}/upload-csv`, {
      method: 'POST',
      body: formData,
    });

    const data = await response.json();
    
    return {
      success: response.ok,
      data: data,
      status: response.status
    };
  } catch (error) {
    return {
      success: false,
      data: {
        status: 'error',
        message: `Network error: ${error.message}`
      },
      status: 0
    };
  }
};
