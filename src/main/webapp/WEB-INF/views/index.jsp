<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="es-MX">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>OrdenarisRiskEngine - Dashboard</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <style>
        body { font-family: 'Inter', 'Segoe UI', sans-serif; }
    </style>
</head>
<body class="bg-gray-50 min-h-screen">

    <!-- Barra de navegacion principal -->
    <nav class="bg-slate-900 border-b border-slate-700 px-6 py-4">
        <div class="max-w-7xl mx-auto flex items-center justify-between">
            <div class="flex items-center gap-3">
                <div class="w-8 h-8 bg-blue-500 rounded-lg flex items-center justify-center">
                    <svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                              d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z"/>
                    </svg>
                </div>
                <div>
                    <span class="text-white font-bold text-lg tracking-tight">Ordenaris</span>
                    <span class="text-blue-400 font-semibold text-lg"> RiskEngine</span>
                </div>
            </div>
            <div class="flex items-center gap-4">
                <a href="/" class="text-white font-medium text-sm bg-slate-700 px-3 py-2 rounded-lg">Dashboard</a>
                <a href="/nueva-solicitud" class="text-slate-300 hover:text-white text-sm px-3 py-2 rounded-lg transition-colors">Nueva Solicitud</a>
                <a href="/historial" class="text-slate-300 hover:text-white text-sm px-3 py-2 rounded-lg transition-colors">Historial</a>
            </div>
        </div>
    </nav>

    <main class="max-w-7xl mx-auto px-6 py-8">

        <!-- Mensaje de confirmacion tras limpiar la base de datos -->
        <c:if test="${not empty mensajeLimpieza}">
            <div class="mb-6 flex items-start gap-3 bg-green-50 border border-green-200 text-green-800 text-sm px-4 py-3 rounded-lg">
                <svg class="w-5 h-5 text-green-500 mt-0.5 flex-shrink-0" fill="currentColor" viewBox="0 0 20 20">
                    <path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd"/>
                </svg>
                <c:out value="${mensajeLimpieza}"/>
            </div>
        </c:if>

        <!-- Mensaje de error tras fallo en limpieza -->
        <c:if test="${not empty errorLimpieza}">
            <div class="mb-6 flex items-start gap-3 bg-red-50 border border-red-200 text-red-800 text-sm px-4 py-3 rounded-lg">
                <svg class="w-5 h-5 text-red-500 mt-0.5 flex-shrink-0" fill="currentColor" viewBox="0 0 20 20">
                    <path fill-rule="evenodd" d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z" clip-rule="evenodd"/>
                </svg>
                <c:out value="${errorLimpieza}"/>
            </div>
        </c:if>

        <!-- Titulo de pagina -->
        <div class="mb-8">
            <h1 class="text-2xl font-bold text-slate-800">Dashboard de Evaluaciones</h1>
            <p class="text-slate-500 text-sm mt-1">Resumen de evaluaciones de riesgo crediticio por nivel</p>
        </div>

        <!-- Tarjetas de estadisticas por nivel de riesgo -->
        <div class="grid grid-cols-1 md:grid-cols-4 gap-4 mb-8">

            <div class="bg-white rounded-xl border border-gray-200 p-5 shadow-sm">
                <div class="flex items-center justify-between mb-3">
                    <span class="text-xs font-semibold text-green-700 bg-green-100 px-2.5 py-1 rounded-full uppercase tracking-wide">Bajo</span>
                    <div class="w-8 h-8 bg-green-100 rounded-lg flex items-center justify-center">
                        <svg class="w-4 h-4 text-green-600" fill="currentColor" viewBox="0 0 20 20">
                            <path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd"/>
                        </svg>
                    </div>
                </div>
                <p class="text-3xl font-bold text-slate-800"><c:out value="${estadisticas['BAJO']}"/></p>
                <p class="text-xs text-slate-500 mt-1">evaluaciones con riesgo bajo</p>
            </div>

            <div class="bg-white rounded-xl border border-gray-200 p-5 shadow-sm">
                <div class="flex items-center justify-between mb-3">
                    <span class="text-xs font-semibold text-yellow-700 bg-yellow-100 px-2.5 py-1 rounded-full uppercase tracking-wide">Medio</span>
                    <div class="w-8 h-8 bg-yellow-100 rounded-lg flex items-center justify-center">
                        <svg class="w-4 h-4 text-yellow-600" fill="currentColor" viewBox="0 0 20 20">
                            <path fill-rule="evenodd" d="M8.257 3.099c.765-1.36 2.722-1.36 3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z" clip-rule="evenodd"/>
                        </svg>
                    </div>
                </div>
                <p class="text-3xl font-bold text-slate-800"><c:out value="${estadisticas['MEDIO']}"/></p>
                <p class="text-xs text-slate-500 mt-1">evaluaciones con riesgo medio</p>
            </div>

            <div class="bg-white rounded-xl border border-gray-200 p-5 shadow-sm">
                <div class="flex items-center justify-between mb-3">
                    <span class="text-xs font-semibold text-orange-700 bg-orange-100 px-2.5 py-1 rounded-full uppercase tracking-wide">Alto</span>
                    <div class="w-8 h-8 bg-orange-100 rounded-lg flex items-center justify-center">
                        <svg class="w-4 h-4 text-orange-600" fill="currentColor" viewBox="0 0 20 20">
                            <path fill-rule="evenodd" d="M12.395 2.553a1 1 0 00-1.45-.385c-.345.23-.614.558-.822.88-.214.33-.403.713-.57 1.116-.334.804-.614 1.768-.84 2.734a31.365 31.365 0 00-.613 3.58 2.64 2.64 0 01-.945-1.067c-.328-.68-.398-1.534-.398-2.654A1 1 0 005.05 6.05 6.981 6.981 0 003 11a7 7 0 1011.95-4.95c-.592-.591-.98-.985-1.348-1.467-.363-.476-.724-1.063-1.207-2.03zM12.12 15.12A3 3 0 017 13s.879.5 2.5.5c0-1 .5-4 1.25-4.5.5 1 .786 1.293 1.371 1.879A2.99 2.99 0 0113 13a2.99 2.99 0 01-.879 2.121z" clip-rule="evenodd"/>
                        </svg>
                    </div>
                </div>
                <p class="text-3xl font-bold text-slate-800"><c:out value="${estadisticas['ALTO']}"/></p>
                <p class="text-xs text-slate-500 mt-1">evaluaciones con riesgo alto</p>
            </div>

            <div class="bg-white rounded-xl border border-gray-200 p-5 shadow-sm">
                <div class="flex items-center justify-between mb-3">
                    <span class="text-xs font-semibold text-red-700 bg-red-100 px-2.5 py-1 rounded-full uppercase tracking-wide">Rechazado</span>
                    <div class="w-8 h-8 bg-red-100 rounded-lg flex items-center justify-center">
                        <svg class="w-4 h-4 text-red-600" fill="currentColor" viewBox="0 0 20 20">
                            <path fill-rule="evenodd" d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z" clip-rule="evenodd"/>
                        </svg>
                    </div>
                </div>
                <p class="text-3xl font-bold text-slate-800"><c:out value="${estadisticas['RECHAZADO']}"/></p>
                <p class="text-xs text-slate-500 mt-1">solicitudes rechazadas</p>
            </div>
        </div>

        <!-- Boton de nueva solicitud y tabla de evaluaciones recientes -->
        <div class="bg-white rounded-xl border border-gray-200 shadow-sm">
            <div class="flex items-center justify-between px-6 py-4 border-b border-gray-100">
                <div>
                    <h2 class="text-base font-semibold text-slate-800">Evaluaciones Recientes</h2>
                    <p class="text-xs text-slate-500 mt-0.5">Ultimas 10 evaluaciones procesadas por el motor</p>
                </div>
                <div class="flex items-center gap-3">
                    <form method="post" action="/limpiar-bd"
                          onsubmit="return confirm('Esta accion eliminara todas las solicitudes y evaluaciones registradas. Los datos de empresas se conservaran. Desea continuar?');">
                        <button type="submit"
                                class="bg-red-600 hover:bg-red-700 text-white text-sm font-medium px-4 py-2 rounded-lg transition-colors">
                            Limpiar BD
                        </button>
                    </form>
                    <a href="/nueva-solicitud"
                       class="bg-blue-600 hover:bg-blue-700 text-white text-sm font-medium px-4 py-2 rounded-lg transition-colors">
                        Nueva Evaluacion
                    </a>
                </div>
            </div>

            <%-- Una sola lista resumen: JOIN hecho en SQL, sin bucles anidados O(n²) --%>
            <c:choose>
                <c:when test="${empty resumen}">
                    <div class="px-6 py-12 text-center">
                        <svg class="w-12 h-12 text-gray-300 mx-auto mb-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                                  d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/>
                        </svg>
                        <p class="text-slate-500 text-sm font-medium">No hay evaluaciones registradas</p>
                        <p class="text-slate-400 text-xs mt-1">Crea la primera evaluacion usando el boton de arriba</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="overflow-x-auto">
                        <table class="w-full text-sm">
                            <thead>
                                <tr class="bg-gray-50 border-b border-gray-100">
                                    <th class="text-left text-xs font-semibold text-slate-500 uppercase tracking-wide px-6 py-3">ID Solicitud</th>
                                    <th class="text-left text-xs font-semibold text-slate-500 uppercase tracking-wide px-6 py-3">Empresa</th>
                                    <th class="text-left text-xs font-semibold text-slate-500 uppercase tracking-wide px-6 py-3">Monto</th>
                                    <th class="text-left text-xs font-semibold text-slate-500 uppercase tracking-wide px-6 py-3">Producto</th>
                                    <th class="text-left text-xs font-semibold text-slate-500 uppercase tracking-wide px-6 py-3">Fecha</th>
                                    <th class="text-left text-xs font-semibold text-slate-500 uppercase tracking-wide px-6 py-3">Nivel de Riesgo</th>
                                    <th class="text-left text-xs font-semibold text-slate-500 uppercase tracking-wide px-6 py-3">Detalle</th>
                                </tr>
                            </thead>
                            <tbody class="divide-y divide-gray-50">
                                <c:forEach var="item" items="${resumen}">
                                <tr class="hover:bg-gray-50 transition-colors">
                                    <td class="px-6 py-4 text-slate-500 font-mono text-xs">#<c:out value="${item.solicitudId}"/></td>
                                    <td class="px-6 py-4 font-medium text-slate-800"><c:out value="${item.nombreEmpresa}"/></td>
                                    <td class="px-6 py-4 text-slate-600">
                                        <fmt:formatNumber value="${item.montoSolicitado}" type="currency" currencySymbol="$" maxFractionDigits="0"/>
                                    </td>
                                    <td class="px-6 py-4 text-slate-500 text-xs"><c:out value="${item.productoFinanciero.etiqueta}"/></td>
                                    <td class="px-6 py-4 text-slate-500 text-xs"><c:out value="${item.fechaSolicitud}"/></td>
                                    <td class="px-6 py-4">
                                        <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-semibold
                                            <c:choose>
                                                <c:when test="${item.nivelRiesgo.name() == 'BAJO'}">text-green-700 bg-green-100</c:when>
                                                <c:when test="${item.nivelRiesgo.name() == 'MEDIO'}">text-yellow-700 bg-yellow-100</c:when>
                                                <c:when test="${item.nivelRiesgo.name() == 'ALTO'}">text-orange-700 bg-orange-100</c:when>
                                                <c:otherwise>text-red-700 bg-red-100</c:otherwise>
                                            </c:choose>">
                                            <c:out value="${item.nivelRiesgo.etiqueta}"/>
                                        </span>
                                    </td>
                                    <td class="px-6 py-4">
                                        <a href="/resultado/${item.evaluacionId}"
                                           class="text-blue-600 hover:text-blue-800 text-xs font-medium hover:underline">
                                            Ver resultado
                                        </a>
                                    </td>
                                </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </main>
</body>
</html>
