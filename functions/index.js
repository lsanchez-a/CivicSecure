const { onRequest } = require("firebase-functions/v2/https");
const { initializeApp, getApps } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");
const { getAuth } = require("firebase-admin/auth");


// ==========================================
// INICIALIZACIÓN PEREZOSA
// ==========================================
// Se inicializa dentro del handler para evitar
// el timeout de carga durante el deploy.

function init() {
  if (getApps().length === 0) {
    initializeApp();
  }
  return {
    db: getFirestore(),
    auth: getAuth()
  };
}


// ==========================================
// API DE REPORTES
// ==========================================

exports.reports = onRequest(async (req, res) => {

  const { db, auth } = init();

  try {

    // ==========================================
    // AUTENTICACIÓN
    // ==========================================

    const authorization = req.headers.authorization || "";

    if (!authorization.startsWith("Bearer ")) {
      return res.status(401).json({
        ok: false,
        error: "Autenticación requerida"
      });
    }

    const idToken = authorization.substring(7);

    let decodedToken;

    try {
      decodedToken = await auth.verifyIdToken(idToken);
    } catch (error) {
      console.error("Token inválido:", error.code, error.message);
      return res.status(401).json({
        ok: false,
        error: "Token de autenticación inválido"
      });
    }


    // ==========================================
    // OBTENER USUARIO AUTENTICADO
    // ==========================================

    const usuario = decodedToken.email;

    if (!usuario) {
      return res.status(401).json({
        ok: false,
        error: "El usuario autenticado no tiene correo"
      });
    }


    // ==========================================
    // GET - CONSULTAR MIS REPORTES
    // ==========================================

    if (req.method === "GET") {

      const snapshot = await db
        .collection("reports")
        .where("usuario", "==", usuario)
        .get();

      // El ordenamiento se hace aquí para no
      // requerir un índice compuesto en Firestore.
      const reportes = snapshot.docs
        .map(doc => ({ id: doc.id, ...doc.data() }))
        .sort((a, b) =>
          (b.creadoEn || "").localeCompare(a.creadoEn || "")
        );

      return res.status(200).json({
        ok: true,
        reportes: reportes
      });
    }


    // ==========================================
    // POST - CREAR REPORTE
    // ==========================================

    if (req.method === "POST") {

      const {
        categoria,
        descripcion,
        latitud,
        longitud
      } = req.body || {};


      // ==========================================
      // VALIDAR DATOS
      // ==========================================

      if (!categoria || !descripcion) {
        return res.status(400).json({
          ok: false,
          error: "categoria y descripcion son obligatorios"
        });
      }

      if (latitud === undefined || longitud === undefined) {
        return res.status(400).json({
          ok: false,
          error: "latitud y longitud son obligatorias"
        });
      }


      // ==========================================
      // CREAR REPORTE
      // ==========================================

      const reporte = {
        categoria,
        descripcion,
        latitud: Number(latitud),
        longitud: Number(longitud),
        usuario: usuario,
        uid: decodedToken.uid,
        estado: "Recibido",
        creadoEn: new Date().toISOString(),
        origen: "api"
      };

      const docRef = await db.collection("reports").add(reporte);


      // ==========================================
      // RESPUESTA POST
      // ==========================================

      return res.status(201).json({
        ok: true,
        id: docRef.id,
        mensaje: "Reporte creado correctamente"
      });
    }


    // ==========================================
    // MÉTODO NO PERMITIDO
    // ==========================================

    return res.status(405).json({
      ok: false,
      error: "Método no permitido"
    });

  } catch (error) {

    console.error("Error en reports:", error);

    return res.status(500).json({
      ok: false,
      error: "Error interno del servidor",
      detalle: error.message
    });
  }
});
