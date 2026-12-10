/**
 * PARA QUÉ SIRVE ESTE ARCHIVO (main.jsx):
 * Es el punto de arranque oficial de toda la aplicación React.
 *
 * QUÉ HACE:
 * Busca el contenedor vacío <div id="root"> en index.html, carga los estilos globales (index.css)
 * y monta el componente principal <App /> en la pantalla del navegador.
 */

// Importa la librería principal de React para poder usar componentes y JSX
import React from 'react';
// Importa ReactDOM para conectar React con el HTML del navegador (DOM)
import ReactDOM from 'react-dom/client';

// Importa el componente raíz App donde vive toda la aplicación
import App from './App.jsx';

// Importa los estilos globales (tarjetas, botones, tablas y modales)
import './index.css';

// 1. PUNTO DE INICIO DE REACT: busca <div id="root"> en index.html y monta <App />
ReactDOM.createRoot(document.getElementById('root')).render(
  // StrictMode ayuda a detectar errores y malas prácticas en desarrollo
  <React.StrictMode>
    {/* Renderiza el componente principal de toda la aplicación */}
    <App />
  </React.StrictMode>
);
