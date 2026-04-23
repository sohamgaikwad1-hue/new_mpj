document.addEventListener("DOMContentLoaded", function () {
    const dateInputs = document.querySelectorAll("input[type='date']");
    const today = new Date().toISOString().split("T")[0];

    dateInputs.forEach(function (input) {
        if (!input.value) {
            input.value = today;
        }
        if (!input.min) {
            input.min = today;
        }
    });

    document.querySelectorAll(".panel, .facility-card, .stat-card, .alert").forEach(function (element, index) {
        element.classList.add("reveal");
        element.style.animationDelay = Math.min(index * 45, 360) + "ms";
    });

    document.querySelectorAll("[data-fill-type]").forEach(function (button) {
        button.addEventListener("click", function () {
            const typeInput = document.getElementById("typeInput");
            if (typeInput) {
                typeInput.value = button.getAttribute("data-fill-type");
                typeInput.focus();
            }
        });
    });
});
