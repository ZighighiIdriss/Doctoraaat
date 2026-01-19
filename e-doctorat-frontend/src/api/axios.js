import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api', // L'adresse de votre serveur Spring Boot
});

export default api;