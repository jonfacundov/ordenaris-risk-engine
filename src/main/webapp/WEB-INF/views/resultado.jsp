<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="es-MX">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Resultado de Evaluacion - OrdenarisRiskEngine</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <style>
        body { font-family: 'Inter', 'Segoe UI', sans-serif; }
    </style>
</head>
<body class="bg-gray-50 min-h-screen">

    <!-- Barra de navegacion -->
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
                <a href="/" class="text-slate-300 hover:text-white text-sm px-3 py-2 rounded-lg transition-colors">Dashboard</a>
                <a href="/nueva-solicitud" class="text-slate-300 hover:text-white text-sm px-3 py-2 rounded-lg transition-colors">Nueva Solicitud</a>
                <a href="/historial" class="text-slate-300 hover:text-white text-sm px-3 py-2 rounded-lg transition-colors">Historial</a>
            </div>
        </div>
    </nav>

    <main class="max-w-4xl mx-auto px-6 py-10">

        <!-- Breadcrumb -->
        <nav class="text-xs text-slate-400 mb-6">
            <a href="/" class="hover:text-slate-600">Dashboard</a>
            <span class="mx-2">/</span>
            <span class="text-slate-600">Resultado de Evaluacion #<c:out value="${evaluacion.id}"/></span>
        </nav>

        <!-- Tarjeta de resultado principal -->
        <c:set var="nivelNombre" value="${evaluacion.nivelRiesgo.name()}"/>

        <div class="bg-white rounded-xl border shadow-sm mb-6
            <c:choose>
                <c:when test='${nivelNombre == "BAJO"}'>border-green-200</c:when>
                <c:when test='${nivelNombre == "MEDIO"}'>border-yellow-200</c:when>
                <c:when test='${nivelNombre == "ALTO"}'>border-orange-200</c:when>
                <c:otherwise>border-red-300</c:otherwise>
            </c:choose>">

            <!-- Encabezado con nivel de riesgo -->
            <div class="px-6 py-5 rounded-t-xl
                <c:choose>
                    <c:when test='${nivelNombre == "BAJO"}'>bg-green-50</c:when>
                    <c:when test='${nivelNombre == "MEDIO"}'>bg-yellow-50</c:when>
                    <c:when test='${nivelNombre == "ALTO"}'>bg-orange-50</c:when>
                    <c:otherwise>bg-red-50</c:otherwise>
                </c:choose>">
                <div class="flex items-center justify-between">
                    <div>
                        <p class="text-xs font-semibold uppercase tracking-widest
                            <c:choose>
                                <c:when test='${nivelNombre == "BAJO"}'>text-green-600</c:when>
                                <c:when test='${nivelNombre == "MEDIO"}'>text-yellow-600</c:when>
                                <c:when test='${nivelNombre == "ALTO"}'>text-orange-600</c:when>
                                <c:otherwise>text-red-600</c:otherwise>
                            </c:choose>
                            mb-1">Resultado Final del Motor</p>
                        <h1 class="text-3xl font-black
                            <c:choose>
                                <c:when test='${nivelNombre == "BAJO"}'>text-green-800</c:when>
                                <c:when test='${nivelNombre == "MEDIO"}'>text-yellow-800</c:when>
                                <c:when test='${nivelNombre == "ALTO"}'>text-orange-800</c:when>
                                <c:otherwise>text-red-800</c:otherwise>
                            </c:choose>">
                            <c:out value="${evaluacion.nivelRiesgo.etiqueta}"/>
                        </h1>
                    </div>
                    <div class="w-16 h-16 rounded-full flex items-center justify-center
                        <c:choose>
                            <c:when test='${nivelNombre == "BAJO"}'>bg-green-100</c:when>
                            <c:when test='${nivelNombre == "MEDIO"}'>bg-yellow-100</c:when>
                            <c:when test='${nivelNombre == "ALTO"}'>bg-orange-100</c:when>
                            <c:otherwise>bg-red-100</c:otherwise>
                        </c:choose>">
                        <c:choose>
                            <c:when test='${nivelNombre == "BAJO"}'>
                                <svg class="w-8 h-8 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M5 13l4 4L19 7"/>
                                </svg>
                            </c:when>
                            <c:when test='${nivelNombre == "RECHAZADO"}'>
                                <svg class="w-8 h-8 text-red-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M6 18L18 6M6 6l12 12"/>
                                </svg>
                            </c:when>
                            <c:otherwise>
                                <svg class="w-8 h-8
                                    <c:choose>
                                        <c:when test='${nivelNombre == "MEDIO"}'>text-yellow-600</c:when>
                                        <c:otherwise>text-orange-600</c:otherwise>
                                    </c:choose>"
                                     fill="currentColor" viewBox="0 0 20 20">
                                    <path fill-rule="evenodd" d="M8.257 3.099c.765-1.36 2.722-1.36 3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z" clip-rule="evenodd"/>
                                </svg>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
                <p class="text-sm mt-3
                    <c:choose>
                        <c:when test='${nivelNombre == "BAJO"}'>text-green-700</c:when>
                        <c:when test='${nivelNombre == "MEDIO"}'>text-yellow-700</c:when>
                        <c:when test='${nivelNombre == "ALTO"}'>text-orange-700</c:when>
                        <c:otherwise>text-red-700</c:otherwise>
                    </c:choose>">
                    <span class="font-semibold">Motivo determinante:</span>
                    <c:out value="${evaluacion.motivoFinal}"/>
                </p>
            </div>

            <!-- Datos de la solicitud -->
            <div class="px-6 py-5 grid grid-cols-2 md:grid-cols-4 gap-4 border-b border-gray-100">
                <div>
                    <p class="text-xs text-slate-400 font-medium uppercase tracking-wide">Empresa</p>
                    <p class="text-sm font-semibold text-slate-800 mt-1"><c:out value="${solicitud.nombreEmpresa}"/></p>
                </div>
                <div>
                    <p class="text-xs text-slate-400 font-medium uppercase tracking-wide">Monto Solicitado</p>
                    <p class="text-sm font-semibold text-slate-800 mt-1">
                        <fmt:formatNumber value="${solicitud.montoSolicitado}" type="currency" currencySymbol="$" maxFractionDigits="2"/>
                    </p>
                </div>
                <div>
                    <p class="text-xs text-slate-400 font-medium uppercase tracking-wide">Producto</p>
                    <p class="text-sm font-semibold text-slate-800 mt-1"><c:out value="${solicitud.productoFinanciero.etiqueta}"/></p>
                </div>
                <div>
                    <p class="text-xs text-slate-400 font-medium uppercase tracking-wide">Fecha Solicitud</p>
                    <p class="text-sm font-semibold text-slate-800 mt-1"><c:out value="${solicitud.fechaSolicitud}"/></p>
                </div>
            </div>

            <!-- ID y fecha de evaluacion -->
            <div class="px-6 py-3 bg-gray-50 rounded-b-xl flex items-center justify-between">
                <p class="text-xs text-slate-400">
                    Evaluacion ID: <span class="font-mono font-semibold text-slate-600">#<c:out value="${evaluacion.id}"/></span>
                    &mdash; Solicitud ID: <span class="font-mono font-semibold text-slate-600">#<c:out value="${solicitud.id}"/></span>
                </p>
                <p class="text-xs text-slate-400">
                    <c:out value="${evaluacion.fechaEvaluacion}"/>
                </p>
            </div>
        </div>

        <!-- Tabla de resultados por regla -->
        <div class="bg-white rounded-xl border border-gray-200 shadow-sm mb-6">
            <div class="px-6 py-4 border-b border-gray-100">
                <h2 class="text-base font-semibold text-slate-800">Detalle de Reglas Evaluadas</h2>
                <p class="text-xs text-slate-500 mt-0.5">
                    Resultado individual de cada regla de negocio del motor
                </p>
            </div>
            <div class="overflow-x-auto">
                <table class="w-full text-sm">
                    <thead>
                        <tr class="bg-gray-50 border-b border-gray-100">
                            <th class="text-left text-xs font-semibold text-slate-500 uppercase tracking-wide px-6 py-3 w-6">#</th>
                            <th class="text-left text-xs font-semibold text-slate-500 uppercase tracking-wide px-6 py-3">Regla</th>
                            <th class="text-left text-xs font-semibold text-slate-500 uppercase tracking-wide px-6 py-3 w-28">Estado</th>
                            <th class="text-left text-xs font-semibold text-slate-500 uppercase tracking-wide px-6 py-3">Descripcion del Resultado</th>
                        </tr>
                    </thead>
                    <tbody class="divide-y divide-gray-50">
                        <c:forEach var="resultado" items="${evaluacion.resultadosReglas}" varStatus="estado">
                            <tr class="hover:bg-gray-50 transition-colors">
                                <td class="px-6 py-4 text-slate-400 font-mono text-xs"><c:out value="${estado.count}"/></td>
                                <td class="px-6 py-4">
                                    <span class="font-semibold text-slate-800"><c:out value="${resultado.nombreRegla}"/></span>
                                </td>
                                <td class="px-6 py-4">
                                    <c:choose>
                                        <c:when test="${resultado.aplicada}">
                                            <span class="inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-xs font-semibold text-red-700 bg-red-100">
                                                <svg class="w-3 h-3" fill="currentColor" viewBox="0 0 20 20">
                                                    <path fill-rule="evenodd" d="M8.257 3.099c.765-1.36 2.722-1.36 3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z" clip-rule="evenodd"/>
                                                </svg>
                                                Aplicada
                                            </span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-xs font-semibold text-green-700 bg-green-100">
                                                <svg class="w-3 h-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M5 13l4 4L19 7"/>
                                                </svg>
                                                No aplica
                                            </span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="px-6 py-4 text-xs text-slate-600 leading-relaxed max-w-xs">
                                    <c:out value="${resultado.descripcion}"/>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>

        <!-- Botones de accion -->
        <div class="flex items-center gap-3">
            <a href="/nueva-solicitud"
               class="bg-blue-600 hover:bg-blue-700 text-white font-semibold text-sm px-5 py-2.5 rounded-lg transition-colors">
                Nueva Evaluacion
            </a>
            <a href="/historial"
               class="border border-gray-300 text-slate-600 hover:text-slate-800 hover:border-gray-400 font-medium text-sm px-5 py-2.5 rounded-lg transition-colors">
                Ver Historial
            </a>
            <a href="/"
               class="text-slate-500 hover:text-slate-700 font-medium text-sm px-5 py-2.5 transition-colors">
                Dashboard
            </a>
        </div>

    </main>
</body>
</html>
