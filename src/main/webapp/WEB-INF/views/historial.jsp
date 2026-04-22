<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="es-MX">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Historial - OrdenarisRiskEngine</title>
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
                <a href="/historial" class="text-white font-medium text-sm bg-slate-700 px-3 py-2 rounded-lg">Historial</a>
            </div>
        </div>
    </nav>

    <main class="max-w-7xl mx-auto px-6 py-8">

        <!-- Encabezado de pagina -->
        <div class="flex items-center justify-between mb-8">
            <div>
                <h1 class="text-2xl font-bold text-slate-800">Historial de Evaluaciones</h1>
                <p class="text-slate-500 text-sm mt-1">Registro completo de solicitudes procesadas por el motor</p>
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
        <div class="bg-white rounded-xl border border-gray-200 shadow-sm">
            <c:choose>
                <c:when test="${empty resumen}">
                    <div class="px-6 py-16 text-center">
                        <svg class="w-12 h-12 text-gray-300 mx-auto mb-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                                  d="M9 5H7a2 2 0 00-2 2v10a2 2 0 002 2h8a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2"/>
                        </svg>
                        <p class="text-slate-500 font-medium">No hay evaluaciones en el historial</p>
                        <p class="text-slate-400 text-xs mt-1">Las evaluaciones procesadas apareceran aqui automaticamente</p>
                        <a href="/nueva-solicitud"
                           class="inline-block mt-4 bg-blue-600 hover:bg-blue-700 text-white text-sm font-medium px-4 py-2 rounded-lg transition-colors">
                            Crear primera evaluacion
                        </a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="overflow-x-auto">
                        <table class="w-full text-sm">
                            <thead>
                                <tr class="bg-gray-50 border-b border-gray-100">
                                    <th class="text-left text-xs font-semibold text-slate-500 uppercase tracking-wide px-6 py-3">ID Eval.</th>
                                    <th class="text-left text-xs font-semibold text-slate-500 uppercase tracking-wide px-6 py-3">Empresa</th>
                                    <th class="text-left text-xs font-semibold text-slate-500 uppercase tracking-wide px-6 py-3">Monto</th>
                                    <th class="text-left text-xs font-semibold text-slate-500 uppercase tracking-wide px-6 py-3">Producto</th>
                                    <th class="text-left text-xs font-semibold text-slate-500 uppercase tracking-wide px-6 py-3">Fecha Solicitud</th>
                                    <th class="text-left text-xs font-semibold text-slate-500 uppercase tracking-wide px-6 py-3">Nivel de Riesgo</th>
                                    <th class="text-left text-xs font-semibold text-slate-500 uppercase tracking-wide px-6 py-3">Motivo</th>
                                    <th class="text-left text-xs font-semibold text-slate-500 uppercase tracking-wide px-6 py-3">Detalle</th>
                                </tr>
                            </thead>
                            <tbody class="divide-y divide-gray-50">
                                <c:forEach var="item" items="${resumen}">
                                <tr class="hover:bg-gray-50 transition-colors">
                                    <td class="px-6 py-4 text-slate-400 font-mono text-xs">#<c:out value="${item.evaluacionId}"/></td>
                                    <td class="px-6 py-4">
                                        <span class="font-medium text-slate-800"><c:out value="${item.nombreEmpresa}"/></span>
                                        <span class="block text-xs text-slate-400 font-mono"><c:out value="${item.empresaId}"/></span>
                                    </td>
                                    <td class="px-6 py-4 text-slate-600 font-medium">
                                        <fmt:formatNumber value="${item.montoSolicitado}" type="currency" currencySymbol="$" maxFractionDigits="0"/>
                                    </td>
                                    <td class="px-6 py-4 text-slate-500 text-xs">
                                        <c:out value="${item.productoFinanciero.etiqueta}"/>
                                    </td>
                                    <td class="px-6 py-4 text-slate-500 text-xs">
                                        <c:out value="${item.fechaSolicitud}"/>
                                    </td>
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
                                    <td class="px-6 py-4 text-slate-500 text-xs max-w-xs truncate"
                                        title="<c:out value='${item.motivoFinal}'/>">
                                        <c:out value="${item.motivoFinal}"/>
                                    </td>
                                    <td class="px-6 py-4">
                                        <a href="/resultado/${item.evaluacionId}"
                                           class="text-blue-600 hover:text-blue-800 text-xs font-medium hover:underline whitespace-nowrap">
                                            Ver detalle
                                        </a>
                                    </td>
                                </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                    <div class="px-6 py-3 bg-gray-50 rounded-b-xl border-t border-gray-100">
                        <p class="text-xs text-slate-400">
                            Mostrando las ultimas <c:out value="${resumen.size()}"/> evaluaciones registradas.
                        </p>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </main>
</body>
</html>
