<#import "utils.ftl" as u>
<@u.page>
    <h1>Ajouter un Arrêt</h1>
    <form action="/arret" method="POST">
        <p>
            <label for="noligne">Numéro ligne</label>
            <input type="number" id="noligne" name="noligne" value="${noligne?c}" readonly />
        </p>
        <p>
            <label for="rang">Rang</label>
            <input type="number" id="rang" name="rang" value="${rang?c}" step="1" min="0" max= "{rang?c}" />
        </p>
        <p>
            <label for="ville">Ville</label>
            <input type="text" id="ville" name="ville"  />
        </p>
        <p>
            <label for="chrono">Chrono (heure décimale):</label>
            <input type="number" id="chrono" name="chrono" step = "0.01" min = "0" max="23.99"/>
        </p>
        <p>
            <input type="submit" value="Ajouter l'Arrêt"/>
        </p>
    </form>
</@u.page>
