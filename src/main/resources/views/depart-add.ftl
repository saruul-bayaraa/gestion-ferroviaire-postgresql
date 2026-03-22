<#import "utils.ftl" as u>
<@u.page>
    <form action="/depart" method="POST">
        <p>
            <label for="noligne">Numéro ligne</label>
            <input type="number" id="noligne" name="noligne" value="${noligne?c}" readonly />
        </p>
        <p>
            <label for="train">Numéro train</label>
            <input type="number" id="notrain" name="notrain" value="${notrain?c}" readonly />
        </p>
        <p>
            <label for="heure">Heure (heure décimale):</label>
            <input type="number" id="heure" name="heure" step = "0.01" min = "0" max="23.99"/>
        </p>
        <p>
            <input type="submit" value="Ajouter le Départ"/>
        </p>
    </form>
</@u.page>
