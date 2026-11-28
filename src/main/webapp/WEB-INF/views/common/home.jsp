
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Malin'Assur — Votre assurance, en toute confiance</title>

    <link href="https://fonts.googleapis.com/css2?family=Cormorant+Garamond:wght@400;500;600;700&family=Inter:wght@400;500;600&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="home-page">

    <header class="home-header">
        <a class="home-brand" href="${pageContext.request.contextPath}/">
            <span class="home-brand-icon">M</span>
            <span>Malin'Assur</span>
        </a>

        <nav class="home-nav" aria-label="Navigation principale">
            <a href="#offres">Nos assurances</a>
            <a href="#avantages">Pourquoi nous ?</a>
            <a class="home-nav-login" href="${pageContext.request.contextPath}/login">
                Se connecter
            </a>
        </nav>
    </header>

    <main>

        <section class="home-hero">
            <div class="home-hero-content">
                <span class="home-eyebrow">L'ASSURANCE REPENSÉE POUR VOUS</span>

                <h1>Protégez l'essentiel.<br>
                    <em>Vivez l'esprit libre.</em>
                </h1>

                <p>
                    Une assurance plus simple, plus claire et plus proche de vous.
                    Découvrez une nouvelle façon de protéger ce qui compte vraiment.
                </p>

                <div class="home-actions">
                    <a class="home-primary-btn" href="#offres">
                        Découvrir nos offres <span aria-hidden="true">↗</span>
                    </a>
                    <a class="home-secondary-btn"
                       href="${pageContext.request.contextPath}/login">
                        Mon espace client
                    </a>
                </div>
            </div>

            <div class="home-hero-signature">
                <span class="home-signature-line"></span>
                Votre assurance, en toute confiance.
            </div>
        </section>

        <section class="home-presentation">

            <span class="home-eyebrow">NOTRE MISSION</span>

            <h2>L'assurance qui s'adapte à votre vie.</h2>

            <div class="home-gold-line"></div>

            <p>
                Chaque étape de la vie apporte de nouveaux projets,
                de nouvelles responsabilités et parfois des imprévus.
                Acheter un véhicule, emménager dans un logement,
                partir à l'étranger ou développer son activité professionnelle
                sont autant de moments qui nécessitent une protection adaptée.
            </p>

            <p>
                Malin'Assur vous accompagne dans ces différentes étapes
                en proposant des solutions qui répondent à la diversité
                de vos besoins. Notre ambition est de vous permettre
                d'avancer dans vos projets avec confiance et sérénité.
            </p>

        </section>

        <section id="offres" class="home-section">

            <div class="home-section-heading">
                <span class="home-eyebrow">NOS SOLUTIONS</span>
                <h2>À chaque étape de votre vie.</h2>
                <p>
                    Parce que chaque situation est différente, Malin'Assur
                    vous propose cinq solutions d'assurance pour protéger
                    votre quotidien, vos biens et votre activité professionnelle.
                </p>
            </div>

            <div class="home-offers home-insurance-grid">

                <article class="home-offer">
                    <span class="home-offer-number">01</span>
                    <h3>Assurance automobile</h3>

                    <p>
                        Prenez la route avec sérénité. Protégez votre véhicule
                        personnel ou professionnel et adaptez votre couverture
                        aux risques rencontrés lors de vos déplacements.
                    </p>

                    <h4>Garantie incluse</h4>
                    <ul class="home-coverage-list">
                        <li>Responsabilité civile</li>
                    </ul>

                    <h4>Garanties optionnelles</h4>
                    <ul class="home-coverage-list">
                        <li>Vol et vandalisme</li>
                        <li>Incendie</li>
                        <li>Tous accidents</li>
                        <li>Assistance 24/7</li>
                    </ul>
                </article>

                <article class="home-offer">
                    <span class="home-offer-number">02</span>
                    <h3>Assurance habitation</h3>

                    <p>
                        Votre logement mérite une protection adaptée.
                        Préservez votre habitation et vos biens face
                        aux imprévus de la vie quotidienne.
                    </p>

                    <h4>Garanties incluses</h4>
                    <ul class="home-coverage-list">
                        <li>Responsabilité civile</li>
                        <li>Incendie</li>
                        <li>Dégât des eaux</li>
                    </ul>

                    <h4>Garantie optionnelle</h4>
                    <ul class="home-coverage-list">
                        <li>Vol et vandalisme</li>
                    </ul>
                </article>

                <article class="home-offer">
                    <span class="home-offer-number">03</span>
                    <h3>Complémentaire santé</h3>

                    <p>
                        Anticipez les imprévus liés à votre santé.
                        Une solution destinée à vous accompagner face
                        aux dépenses médicales et hospitalières,
                        selon les conditions de votre contrat.
                    </p>

                    <h4>Garantie incluse</h4>
                    <ul class="home-coverage-list">
                        <li>Tous accidents</li>
                    </ul>

                    <h4>Garantie optionnelle</h4>
                    <ul class="home-coverage-list">
                        <li>Assistance 24/7</li>
                    </ul>
                </article>

                <article class="home-offer">
                    <span class="home-offer-number">04</span>
                    <h3>Assurance voyage</h3>

                    <p>
                        Partez à la découverte de nouvelles destinations
                        avec davantage de tranquillité. Bénéficiez d'une
                        assistance lors de vos déplacements à l'étranger,
                        selon les conditions de votre contrat.
                    </p>

                    <h4>Garantie incluse</h4>
                    <ul class="home-coverage-list">
                        <li>Assistance 24/7</li>
                    </ul>

                    <h4>Garantie optionnelle</h4>
                    <ul class="home-coverage-list">
                        <li>Vol et vandalisme</li>
                    </ul>
                </article>

                <article class="home-offer">
                    <span class="home-offer-number">05</span>
                    <h3>Responsabilité professionnelle</h3>

                    <p>
                        Exercez votre activité professionnelle avec
                        davantage de sérénité. Protégez-vous contre
                        les conséquences des dommages causés aux tiers
                        dans le cadre de votre activité.
                    </p>

                    <h4>Garantie incluse</h4>
                    <ul class="home-coverage-list">
                        <li>Responsabilité civile</li>
                    </ul>

                    <h4>Garanties optionnelles</h4>
                    <ul class="home-coverage-list">
                        <li>Vol et vandalisme</li>
                        <li>Incendie</li>
                    </ul>
                </article>

            </div>

            <p class="home-coverage-note">
                Les garanties applicables dépendent de la formule
                souscrite et des conditions de votre contrat.
            </p>

        </section>

        <section id="avantages" class="home-bottom">

            <span class="home-eyebrow">L'ESPRIT MALIN'ASSUR</span>

            <h2>Moins de complications.<br>Plus de tranquillité.</h2>

            <div class="home-values-text">

                <h3>Bien plus qu'une assurance, un partenaire de confiance.</h3>

                <p>
                    Comprendre son assurance ne devrait pas être compliqué.
                    Chez Malin'Assur, nous accordons une importance particulière
                    à la clarté des informations et à l'autonomie de nos clients.
                </p>

                <p>
                    De la consultation de vos garanties au suivi de vos sinistres,
                    nous privilégions une expérience accessible et intuitive.
                    Vous disposez des informations nécessaires pour prendre
                    vos décisions et gérer vos démarches à votre rythme.
                </p>

                <p class="home-values-commitment">
                    Notre engagement : vous offrir une expérience d'assurance
                    où la confiance se construit au quotidien.
                </p>

            </div>

            <div class="home-benefits-grid">

                <article class="home-benefit">

                    <span class="home-benefit-icon">
                        <svg viewBox="0 0 24 24" fill="none"
                             stroke="currentColor" stroke-width="1.6">
                            <rect x="3" y="3" width="18" height="18" rx="3"/>
                            <path d="M3 9h18M9 9v12"/>
                        </svg>
                    </span>

                    <h3>Une gestion simplifiée</h3>

                    <p>
                        Retrouvez vos contrats, vos garanties et vos paiements
                        dans un seul espace personnel. Consultez vos informations
                        sans multiplier les démarches et les documents.
                    </p>

                </article>

                <article class="home-benefit">

                    <span class="home-benefit-icon">
                        <svg viewBox="0 0 24 24" fill="none"
                             stroke="currentColor" stroke-width="1.6">
                            <path d="M12 22s8-4 8-11V5l-8-3-8 3v6c0 7 8 11 8 11z"/>
                            <path d="m9 12 2 2 4-4"/>
                        </svg>
                    </span>

                    <h3>Des protections adaptées</h3>

                    <p>
                        Automobile, habitation, santé, voyage ou activité
                        professionnelle : choisissez une assurance adaptée
                        à votre situation grâce aux différentes garanties
                        proposées dans notre catalogue.
                    </p>

                </article>

                <article class="home-benefit">

                    <span class="home-benefit-icon">
                        <svg viewBox="0 0 24 24" fill="none"
                             stroke="currentColor" stroke-width="1.6">
                            <rect x="5" y="4" width="14" height="18" rx="2"/>
                            <path d="M9 10h6M9 14h6M9 18h4"/>
                        </svg>
                    </span>

                    <h3>Un suivi transparent</h3>

                    <p>
                        Gardez une vision claire de votre situation.
                        Déclarez vos sinistres en ligne, consultez
                        l'avancement de vos dossiers et retrouvez
                        l'historique de vos paiements.
                    </p>

                </article>

            </div>

            <div class="home-cta">
                <h3>Votre tranquillité commence ici.</h3>

                <p>
                    Rejoignez Malin'Assur et retrouvez vos assurances
                    dans un espace personnel dédié.
                </p>

                <div class="home-cta-actions">
                    <a class="home-primary-btn"
                       href="${pageContext.request.contextPath}/register">
                        Créer mon compte
                    </a>

                    <a class="home-secondary-btn"
                       href="${pageContext.request.contextPath}/login">
                        Me connecter
                    </a>
                </div>
            </div>

        </section>

    </main>

    <footer class="home-footer">
        <span>© Malin'Assur</span>
        <span>Votre assurance, en toute confiance.</span>
    </footer>

</body>
</html>
