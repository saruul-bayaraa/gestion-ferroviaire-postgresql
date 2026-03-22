<#import "utils.ftl" as u>

  <@u.page>
    <table>
      <tr>
        <th>Numéro de Ligne</th>
        <th>Nom</th>
        <th>Arrêts</th>
        <th></th>
      </tr>
       <#list lignes as ligne>
         <tr>
           <td>${ligne.getNoLigne()}</td>
           <td>${ligne.getNom()}</td>
           <td>
              <a href="/arret?noligne=${ligne.getNoLigne()?c}">Détails</a>
           </td>
           <td>
             <form action="/ligne/supprimer?noligne=${ligne.getNoLigne()?c}" method="POST">
               <input type="submit" value="supprimer"/>
             </form>
           </td>
         </tr>
       </#list>
    </table>

    <p>
        <a href="/ligne/ajout">Ajouter</a>
    </p>    
  </@u.page>
