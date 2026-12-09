<#include "../../master.ftl">

<#macro page_title>Inscripciones</#macro>

<#macro main>
    <div class="max-w-xl mx-auto bg-white shadow-md rounded px-8 pt-6 pb-8 mb-8">
        <h2 class="font-bold text-2xl mb-6">Inscribir estudiante en un curso</h2>

        <#if success??>
            <p id="enrollment-success" class="bg-green-100 text-green-800 p-3 rounded mb-4">${success}</p>
        </#if>
        <#if error??>
            <p id="enrollment-error" class="bg-red-100 text-red-800 p-3 rounded mb-4">${error}</p>
        </#if>

        <#if students?size == 0>
            <p class="bg-yellow-100 text-yellow-800 p-3 rounded mb-4">
                Primero registra al menos un estudiante desde la sección Estudiantes.
            </p>
        </#if>

        <form action="/enrollments" method="post" id="enrollment-form">
            <div class="mb-4">
                <label class="block text-gray-700 text-sm font-bold mb-2" for="studentId">Estudiante</label>
                <select class="block w-full border rounded py-2 px-3" id="studentId" name="studentId" required>
                    <option value="">Selecciona un estudiante</option>
                    <#list students as student>
                        <option value="${student.id}">${student.name} ${student.surname} (${student.email})</option>
                    </#list>
                </select>
            </div>

            <div class="mb-6">
                <label class="block text-gray-700 text-sm font-bold mb-2" for="courseId">Curso</label>
                <select class="block w-full border rounded py-2 px-3" id="courseId" name="courseId" required>
                    <option value="">Cargando cursos...</option>
                </select>
                <p id="courses-load-error" class="text-red-600 mt-2 hidden">No se pudieron cargar los cursos.</p>
            </div>

            <button id="enroll-button" class="bg-green-500 hover:bg-green-700 text-white font-bold py-2 px-4 rounded" type="submit">
                Inscribir estudiante
            </button>
        </form>
    </div>

    <script>
        async function loadCourses(retries = 10) {
            const select = document.getElementById("courseId");
            const error = document.getElementById("courses-load-error");

            try {
                const response = await fetch("http://localhost:8040/courses");
                if (!response.ok) {
                    throw new Error("HTTP " + response.status);
                }

                const courses = await response.json();
                select.innerHTML = '<option value="">Selecciona un curso</option>';

                courses.forEach(function(course) {
                    const option = document.createElement("option");
                    option.value = course.id;
                    option.textContent = course.name + " (" + course.duration + ")";
                    select.appendChild(option);
                });

                // Course projections are event-driven. Refresh briefly so newly created
                // courses become selectable without reloading the whole page.
                if (retries > 0) {
                    setTimeout(function() {
                        loadCourses(retries - 1);
                    }, 1000);
                }
            } catch (e) {
                select.innerHTML = '<option value="">Cursos no disponibles</option>';
                error.classList.remove("hidden");
            }
        }

        loadCourses();
    </script>
</#macro>
