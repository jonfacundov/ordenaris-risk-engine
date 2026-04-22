<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es-MX">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Nueva Solicitud - OrdenarisRiskEngine</title>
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
                <a href="/nueva-solicitud" class="text-white font-medium text-sm bg-slate-700 px-3 py-2 rounded-lg">Nueva Solicitud</a>
                <a href="/historial" class="text-slate-300 hover:text-white text-sm px-3 py-2 rounded-lg transition-colors">Historial</a>
            </div>
        </div>
    </nav>

    <main class="max-w-3xl mx-auto px-6 py-10">

        <!-- Breadcrumb y titulo -->
        <div class="mb-8">
            <nav class="text-xs text-slate-400 mb-2">
                <a href="/" class="hover:text-slate-600">Dashboard</a>
                <span class="mx-2">/</span>
                <span class="text-slate-600">Nueva Solicitud</span>
            </nav>
            <h1 class="text-2xl font-bold text-slate-800">Nueva Evaluacion de Riesgo</h1>
            <p class="text-slate-500 text-sm mt-1">
                Complete los datos de la empresa solicitante para iniciar la evaluacion crediticia.
            </p>
        </div>

        <!-- Mensaje de error si existe -->
        <c:if test="${not empty error}">
            <div class="bg-red-50 border border-red-200 rounded-xl p-4 mb-6 flex items-start gap-3">
                <svg class="w-5 h-5 text-red-500 flex-shrink-0 mt-0.5" fill="currentColor" viewBox="0 0 20 20">
                    <path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clip-rule="evenodd"/>
                </svg>
                <div>
                    <p class="text-sm font-semibold text-red-800">Error al procesar la solicitud</p>
                    <p class="text-sm text-red-600 mt-0.5"><c:out value="${error}"/></p>
                </div>
            </div>
        </c:if>

        <!-- Formulario de solicitud -->
        <div class="bg-white rounded-xl border border-gray-200 shadow-sm">

            <!-- Seccion informativa de reglas -->
            <div class="px-6 py-5 border-b border-gray-100 bg-blue-50 rounded-t-xl">
                <div class="flex items-start gap-3">
                    <svg class="w-5 h-5 text-blue-600 flex-shrink-0 mt-0.5" fill="currentColor" viewBox="0 0 20 20">
                        <path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7-4a1 1 0 11-2 0 1 1 0 012 0zM9 9a1 1 0 000 2v3a1 1 0 001 1h1a1 1 0 100-2v-3a1 1 0 00-1-1H9z" clip-rule="evenodd"/>
                    </svg>
                    <div>
                        <p class="text-sm font-semibold text-blue-800">El motor aplicara 6 reglas de evaluacion</p>
                        <p class="text-xs text-blue-600 mt-0.5">
                            Deuda activa, solicitud vs ventas, antiguedad de empresa, situacion legal,
                            historial de pagos y tipo de producto financiero.
                        </p>
                    </div>
                </div>
            </div>

            <form action="/evaluar" method="post" class="px-6 py-6 space-y-6">

                <!-- Campo: Empresa solicitante -->
                <div>
                    <label for="empresaId" class="block text-sm font-semibold text-slate-700 mb-1.5">
                        Empresa Solicitante
                        <span class="text-red-500 ml-0.5">*</span>
                    </label>
                    <select id="empresaId" name="empresaId" required
                            class="w-full border border-gray-300 rounded-lg px-3 py-2.5 text-sm text-slate-800
                                   focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent
                                   bg-white appearance-none">
                        <option value="">Seleccione una empresa...</option>
                        <c:forEach var="empresa" items="${empresas}">
                            <option value="${empresa.empresaId}">
                                <c:out value="${empresa.nombre}"/> (<c:out value="${empresa.empresaId}"/>)
                            </option>
                        </c:forEach>
                    </select>
                    <p class="text-xs text-slate-400 mt-1">
                        El motor consultara automaticamente los datos financieros, historial y situacion legal.
                    </p>
                </div>

                <!-- Fila: Monto y producto -->
                <div class="grid grid-cols-1 md:grid-cols-2 gap-5">

                    <!-- Campo: Monto solicitado -->
                    <div>
                        <label for="montoSolicitado" class="block text-sm font-semibold text-slate-700 mb-1.5">
                            Monto Solicitado (MXN)
                            <span class="text-red-500 ml-0.5">*</span>
                        </label>
                        <div class="relative">
                            <span class="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400 font-medium text-sm">$</span>
                            <input type="number" id="montoSolicitado" name="montoSolicitado"
                                   min="1" step="0.01" required placeholder="0.00"
                                   class="w-full border border-gray-300 rounded-lg pl-7 pr-3 py-2.5 text-sm text-slate-800
                                          focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"/>
                        </div>
                        <p class="text-xs text-slate-400 mt-1">Monto total del credito en pesos mexicanos.</p>
                    </div>

                    <!-- Campo: Producto financiero -->
                    <div>
                        <label for="productoFinanciero" class="block text-sm font-semibold text-slate-700 mb-1.5">
                            Producto Financiero
                            <span class="text-red-500 ml-0.5">*</span>
                        </label>
                        <select id="productoFinanciero" name="productoFinanciero" required
                                class="w-full border border-gray-300 rounded-lg px-3 py-2.5 text-sm text-slate-800
                                       focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent
                                       bg-white appearance-none">
                            <option value="">Seleccione un producto...</option>
                            <c:forEach var="producto" items="${productos}">
                                <option value="${producto.name()}"><c:out value="${producto.etiqueta}"/></option>
                            </c:forEach>
                        </select>
                        <p class="text-xs text-slate-400 mt-1">
                            Arrendamiento Financiero suma un nivel adicional de riesgo.
                        </p>
                    </div>
                </div>

                <!-- Campo: Fecha de solicitud -->
                <div class="max-w-xs">
                    <label for="fechaSolicitud" class="block text-sm font-semibold text-slate-700 mb-1.5">
                        Fecha de Solicitud
                        <span class="text-red-500 ml-0.5">*</span>
                    </label>
                    <input type="date" id="fechaSolicitud" name="fechaSolicitud"
                           value="${fechaHoy}" required
                           class="w-full border border-gray-300 rounded-lg px-3 py-2.5 text-sm text-slate-800
                                  focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"/>
                    <p class="text-xs text-slate-400 mt-1">Fecha formal de la solicitud de credito.</p>
                </div>

                <!-- Separador -->
                <hr class="border-gray-100">

                <!-- Botones de accion -->
                <div class="flex items-center justify-between pt-2">
                    <a href="/" class="text-sm text-slate-500 hover:text-slate-700 font-medium transition-colors">
                        Cancelar
                    </a>
                    <button type="submit"
                            class="bg-blue-600 hover:bg-blue-700 text-white font-semibold text-sm
                                   px-6 py-2.5 rounded-lg transition-colors shadow-sm">
                        Evaluar Riesgo Crediticio
                    </button>
                </div>

            </form>
        </div>

        <!-- Nota de transparencia sobre las reglas -->
        <div class="mt-6 bg-slate-50 border border-slate-200 rounded-xl p-5">
            <h3 class="text-sm font-semibold text-slate-700 mb-3">Reglas que se aplicaran en esta evaluacion</h3>
            <div class="grid grid-cols-1 md:grid-cols-2 gap-2">
                <div class="flex items-center gap-2 text-xs text-slate-600">
                    <span class="w-4 h-4 bg-slate-200 rounded-full flex-shrink-0 flex items-center justify-center text-slate-500 font-bold">1</span>
                    Deuda activa vencida mayor a 90 dias
                </div>
                <div class="flex items-center gap-2 text-xs text-slate-600">
                    <span class="w-4 h-4 bg-slate-200 rounded-full flex-shrink-0 flex items-center justify-center text-slate-500 font-bold">2</span>
                    Monto mayor a 8 veces las ventas mensuales
                </div>
                <div class="flex items-center gap-2 text-xs text-slate-600">
                    <span class="w-4 h-4 bg-slate-200 rounded-full flex-shrink-0 flex items-center justify-center text-slate-500 font-bold">3</span>
                    Empresa con menos de 18 meses de existencia
                </div>
                <div class="flex items-center gap-2 text-xs text-slate-600">
                    <span class="w-4 h-4 bg-slate-200 rounded-full flex-shrink-0 flex items-center justify-center text-slate-500 font-bold">4</span>
                    Juicio mercantil en curso
                </div>
                <div class="flex items-center gap-2 text-xs text-slate-600">
                    <span class="w-4 h-4 bg-slate-200 rounded-full flex-shrink-0 flex items-center justify-center text-slate-500 font-bold">5</span>
                    Historial perfecto de 12 pagos (reduce riesgo)
                </div>
                <div class="flex items-center gap-2 text-xs text-slate-600">
                    <span class="w-4 h-4 bg-slate-200 rounded-full flex-shrink-0 flex items-center justify-center text-slate-500 font-bold">6</span>
                    Producto de arrendamiento financiero
                </div>
            </div>
        </div>

    </main>
</body>
</html>
