<#include "../../master.ftl">

<#macro page_title>Estudiantes</#macro>

<#macro main>
    <div class="max-w-xl mx-auto bg-white shadow-md rounded px-8 pt-6 pb-8 mb-8">
        <h2 class="font-bold text-2xl mb-6">Registrar estudiante</h2>

        <#if success??>
            <p id="student-success" class="bg-green-100 text-green-800 p-3 rounded mb-4">${success}</p>
        </#if>
        <#if error??>
            <p id="student-error" class="bg-red-100 text-red-800 p-3 rounded mb-4">${error}</p>
        </#if>

        <form action="/students" method="post" id="student-form">
            <div class="mb-4">
                <label class="block text-gray-700 text-sm font-bold mb-2" for="name">Nombre</label>
                <input class="shadow appearance-none border rounded w-full py-2 px-3" id="name" name="name" type="text" required>
            </div>
            <div class="mb-4">
                <label class="block text-gray-700 text-sm font-bold mb-2" for="surname">Apellido</label>
                <input class="shadow appearance-none border rounded w-full py-2 px-3" id="surname" name="surname" type="text">
            </div>
            <div class="mb-6">
                <label class="block text-gray-700 text-sm font-bold mb-2" for="email">Correo electrónico</label>
                <input class="shadow appearance-none border rounded w-full py-2 px-3" id="email" name="email" type="email" required>
            </div>
            <button id="register-student-button" class="bg-blue-500 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded" type="submit">
                Registrar estudiante
            </button>
        </form>
    </div>

    <h2 class="font-sans text-gray-800 text-center text-3xl mb-6">Estudiantes registrados</h2>
    <table class="text-left w-full border-collapse" id="students-table">
        <thead>
        <tr>
            <th class="py-3 px-4 border-b">ID</th>
            <th class="py-3 px-4 border-b">Nombre</th>
            <th class="py-3 px-4 border-b">Apellido</th>
            <th class="py-3 px-4 border-b">Correo</th>
        </tr>
        </thead>
        <tbody id="students-list">
        <#list students as student>
            <tr data-student-id="${student.id}">
                <td class="py-3 px-4 border-b">${student.id}</td>
                <td class="py-3 px-4 border-b">${student.name}</td>
                <td class="py-3 px-4 border-b">${student.surname}</td>
                <td class="py-3 px-4 border-b">${student.email}</td>
            </tr>
        </#list>
        </tbody>
    </table>
</#macro>
