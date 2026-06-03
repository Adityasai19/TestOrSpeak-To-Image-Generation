<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Text/Speak MicroPhone AI Image Generator</title>

    <script src="https://cdn.tailwindcss.com"></script>

    <script>
        let recognition;

        function startMic() {
            const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
            if (!SpeechRecognition) {
                alert("Speech recognition not supported");
                return;
            }

            recognition = new SpeechRecognition();
            recognition.lang = "en-US";

            recognition.onresult = function (event) {
                document.getElementById("prompt").value =
                        event.results[0][0].transcript;
            };

            recognition.start();
        }
    </script>
</head>

<body class="bg-slate-100 min-h-screen flex items-center justify-center">

<div class="w-full max-w-3xl bg-white p-8 rounded-xl shadow">

    <h1 class="text-2xl font-bold text-slate-900 mb-4">Freepik AI Image Generator</h1>

    <!-- 🌟 SHOW ERROR MESSAGE IF API FAILS -->
    <c:if test="${not empty error}">
        <div class="mb-4 p-4 bg-red-200 text-red-900 rounded">
            <strong>Error:</strong> ${error}
        </div>
    </c:if>

    <form method="post" action="/generate" class="space-y-4">

        <textarea id="prompt" name="prompt"
                  class="w-full border border-slate-300 p-3 rounded"
                  rows="4"
                  placeholder="Describe the image..."></textarea>

        <button type="button"
                onclick="startMic()"
                class="px-4 py-2 bg-slate-800 text-white rounded">
            🎤 Speak Prompt
        </button>

        <div class="flex gap-4 mt-3">
            <label><input type="radio" name="orientation" value="landscape" checked> Landscape</label>
            <label><input type="radio" name="orientation" value="portrait"> Portrait</label>
        </div>

        <button type="submit"
                class="w-full bg-slate-900 text-white py-2 rounded">
            Generate Image
        </button>
    </form>

    <c:if test="${not empty result}">
        <div class="mt-8 border-t pt-6">

            <img class="border rounded max-h-[600px]"
                 src="data:image/png;base64,${result.base64Image}" />

            <h2 class="text-lg font-bold mt-4">Image Details</h2>
            <ul class="text-sm mt-2 space-y-1">
                <li><strong>ID:</strong> ${result.id}</li>
                <li><strong>Size:</strong> ${result.size}</li>
                <li><strong>Orientation:</strong> ${result.orientation}</li>
                <li><strong>Model:</strong> ${result.modelVersion}</li>
                <li><strong>Steps:</strong> ${result.steps}</li>
                <li><strong>Guidance:</strong> ${result.guidanceScale}</li>
                <li><strong>Prompt Used:</strong> ${result.prompt}</li>
            </ul>
        </div>
    </c:if>

</div>

</body>
</html>
