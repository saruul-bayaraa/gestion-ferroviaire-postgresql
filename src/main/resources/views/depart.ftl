<#import "utils.ftl" as u>

<@u.page>
    <table>
        <tr>
            <th>Numéro de Ligne</th>
            <th>Heure</th>
            <th></th>
        </tr>
        <#list departs as depart>
            <tr>
                <td>${depart.getNoLigne()}</td>
                <td>${depart.getHeure()}</td>
                <td>
                    <form action="/depart/supprimer?notrain=${depart.getNotrain()?c}" method="POST">
                        <input type="submit" value="supprimer"/>
                    </form>
                </td>
            </tr>
        </#list>
    </table>

    <p>
        <a href="/depart/ajout?notrain=${notrain?c}">Ajouter</a>
    </p>   

</@u.page>
