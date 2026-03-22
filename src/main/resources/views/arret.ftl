<#import "utils.ftl" as u>

<@u.page>
    <table>
        <tr>
            <th>Numéro de Ligne</th>
            <th>Rang</th>
            <th>Ville</th>
            <th>Chrono</th>
            <th></th>
        </tr>
        <#list arrets as arret>
            <tr>
                <td>${arret.getNoLigne()}</td>
                <td>${arret.getRang()}</td>
                <td>${arret.getVille()}</td>
                <td>${arret.getChrono()}</td>
                <td>
                    <form action="/arret/supprimer?noligne=${arret.getNoLigne()?c}&rang=${arret.getRang()?c}" method="POST">
                        <input type="submit" value="supprimer"/>
                    </form>
                </td>
            </tr>
        </#list>
    </table>

    <p>
        <a href="/arret/ajout?noligne=${noligne?c}&rang=${rang?c}">Ajouter</a>
    </p>   

</@u.page>
