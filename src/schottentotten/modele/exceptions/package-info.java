/**
 * Exceptions du jeu : toutes héritent de {@code SchottenTottenException}.
 *
 * <p>Ce sont des exceptions contrôlées, pour que chaque appelant décide quoi faire d'un coup
 * refusé ({@code CoupInvalideException}), d'une revendication impossible
 * ({@code RevendicationInvalideException}) ou d'une pioche vide ({@code PiocheException}).
 * Un coup refusé ne modifie jamais la partie.</p>
 */
package schottentotten.modele.exceptions;
