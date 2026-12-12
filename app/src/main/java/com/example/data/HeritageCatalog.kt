package com.example.data

import com.example.R
import com.example.model.ArchivalToneMode
import com.example.model.ArchitecturalHighlight
import com.example.model.GalleryPhoto
import com.example.model.HeritageLandmark
import com.example.model.HeritageQuestion
import com.example.model.LandmarkPinKind
import com.example.model.QuizOption
import com.example.model.RestorationMilestone

object HeritageCatalog {

    const val HERO_AR_CARD_IMAGE_URL =
        "https://lh3.googleusercontent.com/aida/ALJJyrC_RnMVGy7KUz-dJytDqpHlLg7bUgxzuNBp6qNOomN9eRp1mq3V2s12d03dZrqbYPDEMfVM3iqQZp8reP1vAJB7LaRDoPmDLEjqUre5UXwwUaMwLfADOPAWGNqh0ZixhQI2Qx_BEoaShggTrsDxG9NxWcWVhtgIc72U10nQPXQ0mvatyImStPLhbwYY5Y2GVdtCNxNEoYaWTocNfyv-D2MA6LSABKJfEiIX15kRvgNyBC7m9c-u8Q"

    const val AR_CAMERA_PAOAY_CARD_URL =
        "https://lh3.googleusercontent.com/aida/ALJJyrD8V86cvkfGkoXjm4nGd1HMizy1vcbjBmlqpFPMCM2GREOBrPylRX5aZzG8pOLdDBPrjQ6P_B8tHWqCU4_oKgT25rKGORSiSODrdUNH-mPYZizpdV-JiDPx6lLk77O12raE2BCeuyZ0CUrmdXcZCuTYxZm1bwSUiig-h0lPK9T_ueiP8RU6ng9pFE0Lpy-nek-EvkqFJPFOogo7ywZnW7Gr5YQVRKEs3CplZtPhVh9JHSNt-ezTQwswSPxG7GM6"

    private const val PAOAY_CHURCH_URL =
        "https://lh3.googleusercontent.com/aida/ALJJyrDrmWAk0McXArmJHUnAk9tWpXAnlbzG5brU2CBqfGk2YugfaAgPK6k6zeXTQ1vmMq4h3-uPllql4-RzuiJiT1OqwDPW8DvNyYdV7EtArG794DkllkrwinL4f9G-vaNZs19P875Ub9tNc5-nW6GJBo6buVpxgBnmeWMx-TWfK--8gRVTg_pxbs2Y5fJQ4hsSIs_09xXjMKommsXIulBD8TExdGNvE7aQN2y0Yxxnh_WzSL1CZUZg9w"

    private const val PAOAY_ARCHIVAL_1890_URL =
        "https://lh3.googleusercontent.com/aida/ALJJyrBltQFJFjiuS0H_ZjrdZdWjwvDkUKjFWRhRVwenU_YCl7tjHJDTUqazC0QA5oXiK-lQOyPbE3kG3pzFUBj78BjlnLWq56ya9U1QNbvic3MU7RO0U03xFcVdfAiJxyvQB75qfPBLGE4KHXOv7OV6W4dWsVescX3pVZDkNKpnbcOT9Xwl451KijLY11snJHf2t_EGYhiqZKQEMW3BJFBc1rcBt_xYM6hX0gnw092AJ-WDylBGBl0v74o-mvQj4AqW"

    private const val CAPE_BOJEADOR_URL =
        "https://lh3.googleusercontent.com/aida/ALJJyrCRuvDnIANG4VgB72KgRC8frzIESIKZ_ZYXF7pcwKCQCENAebFEUP6Wr4GziKP49JEPmtVy1bsocQADrjSC3t6LmUx4oOnPszi-72gAvdxmui_EzrrK4s1UT3_K-saKT9gJ-bstKJOkMnOXwPJGQJNpX2tLaeXx6pH0WIPLRiwDquTxvpIFdC0DgIoqkwJnNvwHObNbVxtEX4MizHphWF_bKmd-THce5f7lW9lF1GIZJen2taRH3AOM"

    private const val BANGUI_WINDMILLS_URL =
        "https://lh3.googleusercontent.com/aida/ALJJyrAj5iq6IXiUBmDWhnpE_SR1pnx8XNfOAykNgwkahR9XonDh_oPYtGuJwLY4U744QP7n-gTzqGvLIKBlMnwNEUuGyciQ4Bs_Qq_VBMaHVKYu_9MJ5CHzp0i1BbtlAJuyeUoUNwncmzSdriTTfkJMqdiiqNS8MQn_GjYh2e_p6G3csc0aIi-SqxqULiC1mX_9nlX0otOQzZiXMDys8iCNnsPtvIt96LJHxBsev4FdNgrhx_r4Ya3Oq5aRh0ii"

    private const val MALACANANG_NORTH_URL =
        "https://lh3.googleusercontent.com/aida/ALJJyrBZ7PBdg_Y8u5E4Q1n1avpxtsqTnkaq_Un0pkx7u5-s_IVnqYcyYC8ZVjFUPSd0eqB332FPB4gJU4eu0mng3Y88bdcRbAnmhfM7m4smxr4Jz_GcKCxOOTD_7t5YWLPB2sZjAbtSGaYzxEJiRlCaNH-nEocrfjz6OF42rokn9hJIm87PRjFK3StyTTP1YT4Oal3DDN8NkYMBmUUCo3ekDQ4qo84LZMhUdCOM3rsO3spLtpIlSTC9YyctQtA"

    private const val LA_PAZ_DUNES_URL =
        "https://lh3.googleusercontent.com/aida/ALJJyrC9Sa1A1m9y--Mnus6Z4ehwzroGjgOFyynCCqX1L_cW0wiBSU568FHFewTXXDL-Qa1QF5o_6P0CJlTatrF09lsp7LjqX9ux6UlJbIVGb4JjO8iiLu1QPlS7vJ3XmkUtPGaNd1WR7ELvXqhf-xd0VAX2FsT0PZkVHHMvfSne143zavOYWSVTuGLaQM7SivCUBT4H3djGShQayTuTmG1MRXBgylFv2T-Um3PS9548_51WNqnMY6Rm"

    val HERO_AR_CARD_DRAWABLE_RES: Int = R.drawable.img_paoay_church

    val landmarks: List<HeritageLandmark> = listOf(
        HeritageLandmark(
            id = "paoay_church",
            title = "Saint Augustine Church (Paoay Church)",
            shortTitle = "Saint Augustine Church",
            mapPinLabel = "Paoay",
            municipality = "Paoay, Ilocos Norte",
            cardCode = "Paoay Card #01",
            eraAndStyleSummary = "Built 1710 • Earthquake Baroque Architecture • Paoay, Ilocos Norte",
            distanceKm = "14.2 km",
            driveTime = "21 min",
            coordinatesLabel = "18.0615° N, 120.5214° E",
            latitude = 18.0615,
            longitude = 120.5214,
            mapXFraction = 136f / 412f,
            mapYFraction = 336f / 380f,
            pinKind = LandmarkPinKind.CHURCH,
            unescoBadge = "UNESCO World Heritage",
            heroImageUrl = PAOAY_CHURCH_URL,
            heroDrawableResId = R.drawable.img_paoay_church,
            gallery = listOf(
                GalleryPhoto(
                    id = "paoay_2026",
                    label = "2026",
                    eraBadge = "Present-Day Photography",
                    imageUrl = PAOAY_CHURCH_URL,
                    drawableResId = R.drawable.img_paoay_church,
                    toneMode = ArchivalToneMode.PRESENT_DAY,
                    contentDescription = "Saint Augustine Church present-day facade"
                ),
                GalleryPhoto(
                    id = "paoay_1890",
                    label = "c. 1890",
                    eraBadge = "19th-Century Colonial Print",
                    imageUrl = PAOAY_ARCHIVAL_1890_URL,
                    drawableResId = R.drawable.img_paoay_church,
                    toneMode = ArchivalToneMode.SEPIA_LITHOGRAPH_1890,
                    contentDescription = "19th-century lithograph print of Paoay Church"
                ),
                GalleryPhoto(
                    id = "paoay_field",
                    label = "Field View",
                    eraBadge = "Courtyard & Souvenir Card",
                    imageUrl = AR_CAMERA_PAOAY_CARD_URL,
                    drawableResId = R.drawable.img_paoay_church,
                    toneMode = ArchivalToneMode.FIELD_CARD_PERSPECTIVE,
                    contentDescription = "Paoay Church courtyard and ISTORYA souvenir card view"
                )
            ),
            spatialSummary = "Standing directly ahead of you are 24 massive coral-stone buttresses engineered to absorb seismic shocks. The detached three-story bell tower to the right served as an observation post during the 1896 revolution.",
            ilokanoIntro = "Naimbag nga aldaw! Daytoy ti Simbaan ti San Agustin idiay Paoay.",
            audioDurationSeconds = 105,
            chronicleTitle = "Chronicle of Faith & Seismic Resilience",
            narrativeParagraphs = listOf(
                "Commissioned by Augustinian friar Fr. Antonio Estavillo in 1694 and completed in 1710, Saint Augustine Church of Paoay was built by Ilocano artisans using kiln-fired bricks, coral stone blocks, and sugarcane-juice lime mortar.",
                "Following devastating tremors in 1706 and 1927, its low-slung nave and sweeping lateral buttresses preserved the sanctuary intact, earning UNESCO World Heritage inscription in 1993 under Baroque Churches of the Philippines."
            ),
            primaryCitations = listOf(
                "UNESCO World Heritage List Ref. 677bis (1993)",
                "National Historical Commission of the Philippines Marker (1973)"
            ),
            structuralHighlights = listOf(
                ArchitecturalHighlight(
                    title = "24 Volute Coral-Stone Buttresses",
                    description = "Up to 1.67 meters thick at the base, anchoring the lateral walls against ground liquefaction.",
                    iconName = "foundation"
                ),
                ArchitecturalHighlight(
                    title = "Detached 3-Story Bell Tower",
                    description = "Positioned away from the nave so falling masonry cannot crush the sanctuary during earthquakes.",
                    iconName = "castle"
                )
            ),
            restorationTimeline = listOf(
                RestorationMilestone("1973", "Declared a National Cultural Treasure via Presidential Decree No. 260."),
                RestorationMilestone("1993", "Inscribed as a UNESCO World Heritage Site."),
                RestorationMilestone("2020–2025", "Lime-mortar conservation and structural laser-scanning archive completed.")
            ),
            routeWaypoints = listOf(
                "Depart Laoag City Plaza South via Manila North Road",
                "Turn right onto Batac–Paoay Heritage Spur (9.4 km)",
                "Arrive at Paoay Plaza Courtyard & Visitor Drop-Off"
            )
        ),
        HeritageLandmark(
            id = "cape_bojeador",
            title = "Cape Bojeador Lighthouse",
            shortTitle = "Cape Bojeador Lighthouse",
            mapPinLabel = "Cape Bojeador",
            municipality = "Burgos, Ilocos Norte",
            cardCode = "Burgos Card #02",
            eraAndStyleSummary = "Lit 1892 • Spanish Colonial Brick Beacon • Burgos, Ilocos Norte",
            distanceKm = "38.4 km",
            driveTime = "48 min",
            coordinatesLabel = "18.5134° N, 120.5986° E",
            latitude = 18.5134,
            longitude = 120.5986,
            mapXFraction = 200f / 412f,
            mapYFraction = 88f / 380f,
            pinKind = LandmarkPinKind.LIGHTHOUSE,
            unescoBadge = null,
            heroImageUrl = CAPE_BOJEADOR_URL,
            heroDrawableResId = R.drawable.img_cape_bojeador,
            gallery = listOf(
                GalleryPhoto(
                    id = "bojeador_present",
                    label = "2026",
                    eraBadge = "Present-Day Photography",
                    imageUrl = CAPE_BOJEADOR_URL,
                    drawableResId = R.drawable.img_cape_bojeador,
                    toneMode = ArchivalToneMode.PRESENT_DAY,
                    contentDescription = "Cape Bojeador Lighthouse atop Vigia de Nagpartian hill"
                ),
                GalleryPhoto(
                    id = "bojeador_archival",
                    label = "1892 Design",
                    eraBadge = "Spanish Maritime Archive",
                    imageUrl = PAOAY_ARCHIVAL_1890_URL,
                    drawableResId = R.drawable.img_cape_bojeador,
                    toneMode = ArchivalToneMode.SEPIA_LITHOGRAPH_1890,
                    contentDescription = "Colonial architectural plate from late 19th-century Luzon"
                ),
                GalleryPhoto(
                    id = "bojeador_field",
                    label = "Headland",
                    eraBadge = "Burgos Ridge Panorama",
                    imageUrl = BANGUI_WINDMILLS_URL,
                    drawableResId = R.drawable.img_bangui_windmills,
                    toneMode = ArchivalToneMode.PRESENT_DAY,
                    contentDescription = "Northern Ilocos coastline overlooking Bangui Bay"
                )
            ),
            spatialSummary = "Rising 160 meters above the West Philippine Sea atop Vigia de Nagpartian hill, this octagonal brick tower has guided galleons and freighters since March 30, 1892. Its original bronze-framed pavilion crowns the highest active colonial lighthouse in the Philippines.",
            ilokanoIntro = "Naimbag nga aldaw! Daytoy ti Faro ti Cape Bojeador idiay Burgos.",
            audioDurationSeconds = 96,
            chronicleTitle = "Guiding Beacon of Luzon's Northwestern Cape",
            narrativeParagraphs = listOf(
                "Designed by Magín Pers y Pers in 1887 and completed under Guillermo Brockman, Cape Bojeador Lighthouse was erected to safeguard vessels rounding the treacherous reefs off Nagpartian headland.",
                "First illuminated on March 30, 1892 with a first-order Fresnel lens crafted in Paris, the 20-meter masonry tower and surrounding keeper's quarters remain an enduring monument of maritime engineering."
            ),
            primaryCitations = listOf(
                "National Historical Commission of the Philippines Heritage Marker (2004)",
                "National Cultural Treasure Proclamation (2005)"
            ),
            structuralHighlights = listOf(
                ArchitecturalHighlight(
                    title = "Octagonal Kiln-Fired Brick Tower",
                    description = "20-meter masonry shaft built to resist typhoon-force monsoon gusts off the South China Sea.",
                    iconName = "foundation"
                ),
                ArchitecturalHighlight(
                    title = "Parisian Fresnel Lantern Pavilion",
                    description = "Original bronze-framed cupola housing the historic revolving coastal beacon mechanism.",
                    iconName = "castle"
                )
            ),
            restorationTimeline = listOf(
                RestorationMilestone("1892", "First lit on March 30, guiding ships along the northern Luzon trade corridor."),
                RestorationMilestone("2004", "Declared a National Historical Landmark by the National Historical Institute."),
                RestorationMilestone("2018–2024", "Masonry lime-wash conservation and museum gallery restoration completed.")
            ),
            routeWaypoints = listOf(
                "Head north from Laoag along Manila North Road (34.2 km)",
                "Ascend Burgos Lighthouse Winding Access Road (4.2 km)",
                "Arrive at Vigia de Nagpartian Ridge Parking"
            )
        ),
        HeritageLandmark(
            id = "bangui_windmills",
            title = "Bangui Wind Farm",
            shortTitle = "Bangui Wind Farm",
            mapPinLabel = "Bangui",
            municipality = "Bangui, Ilocos Norte",
            cardCode = "Bangui Card #03",
            eraAndStyleSummary = "Commissioned 2005 • Coastal Renewable Landmark • Bangui, Ilocos Norte",
            distanceKm = "52.1 km",
            driveTime = "64 min",
            coordinatesLabel = "18.5326° N, 120.7155° E",
            latitude = 18.5326,
            longitude = 120.7155,
            mapXFraction = 296f / 412f,
            mapYFraction = 16f / 380f,
            pinKind = LandmarkPinKind.WIND_FARM,
            unescoBadge = null,
            heroImageUrl = BANGUI_WINDMILLS_URL,
            heroDrawableResId = R.drawable.img_bangui_windmills,
            gallery = listOf(
                GalleryPhoto(
                    id = "bangui_present",
                    label = "2026",
                    eraBadge = "Present-Day Photography",
                    imageUrl = BANGUI_WINDMILLS_URL,
                    drawableResId = R.drawable.img_bangui_windmills,
                    toneMode = ArchivalToneMode.PRESENT_DAY,
                    contentDescription = "Bangui Wind Farm turbines curving along Bangui Bay"
                ),
                GalleryPhoto(
                    id = "bangui_cape",
                    label = "Bay Ridge",
                    eraBadge = "Northern Monsoon Corridor",
                    imageUrl = CAPE_BOJEADOR_URL,
                    drawableResId = R.drawable.img_cape_bojeador,
                    toneMode = ArchivalToneMode.PRESENT_DAY,
                    contentDescription = "Elevated headland looking toward the wind corridor"
                ),
                GalleryPhoto(
                    id = "bangui_coast",
                    label = "Shoreline",
                    eraBadge = "Ilocos Coastal Dunes",
                    imageUrl = LA_PAZ_DUNES_URL,
                    drawableResId = R.drawable.img_la_paz_dunes,
                    toneMode = ArchivalToneMode.PRESENT_DAY,
                    contentDescription = "Coastal sand and sea along western Ilocos Norte"
                )
            ),
            spatialSummary = "Lining a dramatic nine-kilometer crescent along Bangui Bay, twenty 70-meter wind turbines harness the northeast Amihan monsoon. Opened in 2005 as Southeast Asia's first commercial wind farm, it supplies clean energy across Ilocos Norte.",
            ilokanoIntro = "Naimbag nga aldaw! Daytoy dagiti molino ti angin idiay Bangui Bay.",
            audioDurationSeconds = 88,
            chronicleTitle = "Harnessing the Amihan Along Bangui Bay",
            narrativeParagraphs = listOf(
                "Conceived after a 1996 wind-mapping study identified Bangui Bay's uninterrupted ocean fetch, the project broke ground in 2005 with 15 Vestas turbines spaced in a single arc facing the West Philippine Sea.",
                "Expanded to 20 turbines by 2008, the wind farm became both a pioneering clean-energy milestone for the Philippines and an iconic symbol of modern Ilocos Norte engineering."
            ),
            primaryCitations = listOf(
                "Department of Energy Renewable Heritage Milestone Record (2005)",
                "Ilocos Norte Provincial Tourism Coastal Circuit Guide"
            ),
            structuralHighlights = listOf(
                ArchitecturalHighlight(
                    title = "70-Meter Tubular Steel Towers",
                    description = "Spaced 326 meters apart along the black-sand arc to minimize wake turbulence.",
                    iconName = "foundation"
                ),
                ArchitecturalHighlight(
                    title = "41-Meter Composite Rotor Blades",
                    description = "Automated pitch control optimizes capture from seasonal northeast monsoon winds.",
                    iconName = "castle"
                )
            ),
            restorationTimeline = listOf(
                RestorationMilestone("2005", "Phase I energized with 15 coastal turbines generating 24.75 MW."),
                RestorationMilestone("2008", "Phase II added 5 turbines, completing the 20-turbine bay crescent."),
                RestorationMilestone("2022–2025", "Coastal promenade and educational renewable energy boardwalk upgraded.")
            ),
            routeWaypoints = listOf(
                "Follow Manila North Road past Burgos coastal cliffs (46.0 km)",
                "Turn onto Bangui Bay Shoreline Viewpoint Road (6.1 km)",
                "Arrive at Turbine #01 Promenade & Visitor Pavilion"
            )
        ),
        HeritageLandmark(
            id = "malacanang_north",
            title = "Malacañang of the North",
            shortTitle = "Malacañang of the North",
            mapPinLabel = "Suba",
            municipality = "Suba, Paoay",
            cardCode = "Suba Card #04",
            eraAndStyleSummary = "Built 1977 • Ilocano Heritage Mansion • Suba, Paoay",
            distanceKm = "16.8 km",
            driveTime = "24 min",
            coordinatesLabel = "18.0819° N, 120.5318° E",
            latitude = 18.0819,
            longitude = 120.5318,
            mapXFraction = 184f / 412f,
            mapYFraction = 288f / 380f,
            pinKind = LandmarkPinKind.MANSION,
            unescoBadge = null,
            heroImageUrl = MALACANANG_NORTH_URL,
            heroDrawableResId = R.drawable.img_malacanang_north,
            gallery = listOf(
                GalleryPhoto(
                    id = "malacanang_present",
                    label = "2026",
                    eraBadge = "Present-Day Photography",
                    imageUrl = MALACANANG_NORTH_URL,
                    drawableResId = R.drawable.img_malacanang_north,
                    toneMode = ArchivalToneMode.PRESENT_DAY,
                    contentDescription = "Malacañang of the North overlooking Paoay Lake"
                ),
                GalleryPhoto(
                    id = "malacanang_paoay",
                    label = "Nearby Paoay",
                    eraBadge = "Paoay Cultural Basin",
                    imageUrl = PAOAY_CHURCH_URL,
                    drawableResId = R.drawable.img_paoay_church,
                    toneMode = ArchivalToneMode.PRESENT_DAY,
                    contentDescription = "Neighboring heritage architecture in Paoay"
                ),
                GalleryPhoto(
                    id = "malacanang_dunes",
                    label = "Lakeside",
                    eraBadge = "Suba Coastal Corridor",
                    imageUrl = LA_PAZ_DUNES_URL,
                    drawableResId = R.drawable.img_la_paz_dunes,
                    toneMode = ArchivalToneMode.PRESENT_DAY,
                    contentDescription = "Coastal sand landscape near Suba and Laoag"
                )
            ),
            spatialSummary = "Overlooking the tranquil waters of Paoay Lake, this sprawling two-story mansion blends traditional Spanish-Ilocano capiz windows and sweeping verandas. Now preserved as a provincial museum, its seven themed galleries chronicle Ilocos Norte history.",
            ilokanoIntro = "Naimbag nga aldaw! Daytoy ti Malacañang ti Amianan idiay Suba, Paoay.",
            audioDurationSeconds = 92,
            chronicleTitle = "Lakeside Museum Overlooking Paoay Lake",
            narrativeParagraphs = listOf(
                "Constructed in 1977 along the western shore of Paoay Lake in Barangay Suba, Malacañang of the North showcases wide timber eaves, wrought-iron grilles, and shell-paned capiz galleries inspired by ancestral bahay-na-bato residences.",
                "Transferred to the Provincial Government of Ilocos Norte in 2010 and opened as a public heritage museum in 2011, it houses archival exhibits on regional agriculture, education, and local governance."
            ),
            primaryCitations = listOf(
                "Provincial Government of Ilocos Norte Museum Registry (2011)",
                "Paoay Lake Protected Landscape Conservation Plan"
            ),
            structuralHighlights = listOf(
                ArchitecturalHighlight(
                    title = "Capiz-Shell Veranda Galleries",
                    description = "Translucent window panels filter tropical lakeside glare while inviting cooling breezes.",
                    iconName = "foundation"
                ),
                ArchitecturalHighlight(
                    title = "Grand Reception & Seven Exhibits",
                    description = "Curated halls preserving archival photography, heirloom furniture, and regional artifacts.",
                    iconName = "castle"
                )
            ),
            restorationTimeline = listOf(
                RestorationMilestone("1977", "Completed overlooking Paoay Lake in Barangay Suba."),
                RestorationMilestone("2011", "Reopened as a provincial heritage museum open to travelers."),
                RestorationMilestone("2021–2025", "Lakeside boardwalk and archival gallery conservation completed.")
            ),
            routeWaypoints = listOf(
                "Travel south from Laoag via Airport–Suba Coastal Road (11.5 km)",
                "Continue along Paoay Lake Scenic Perimeter Drive (5.3 km)",
                "Arrive at Malacañang of the North Courtyard"
            )
        ),
        HeritageLandmark(
            id = "la_paz_dunes",
            title = "La Paz Sand Dunes",
            shortTitle = "La Paz Sand Dunes",
            mapPinLabel = "La Paz",
            municipality = "Laoag City",
            cardCode = "Laoag Card #05",
            eraAndStyleSummary = "Geological Heritage • 85 Sq. Km Coastal Desert • Laoag City",
            distanceKm = "8.5 km",
            driveTime = "16 min",
            coordinatesLabel = "18.2108° N, 120.5442° E",
            latitude = 18.2108,
            longitude = 120.5442,
            mapXFraction = 112f / 412f,
            mapYFraction = 192f / 380f,
            pinKind = LandmarkPinKind.DUNES,
            unescoBadge = null,
            heroImageUrl = LA_PAZ_DUNES_URL,
            heroDrawableResId = R.drawable.img_la_paz_dunes,
            gallery = listOf(
                GalleryPhoto(
                    id = "dunes_present",
                    label = "2026",
                    eraBadge = "Present-Day Photography",
                    imageUrl = LA_PAZ_DUNES_URL,
                    drawableResId = R.drawable.img_la_paz_dunes,
                    toneMode = ArchivalToneMode.PRESENT_DAY,
                    contentDescription = "La Paz Sand Dunes ridges under golden coastal light"
                ),
                GalleryPhoto(
                    id = "dunes_bay",
                    label = "North Coast",
                    eraBadge = "Ilocos Wind Corridor",
                    imageUrl = BANGUI_WINDMILLS_URL,
                    drawableResId = R.drawable.img_bangui_windmills,
                    toneMode = ArchivalToneMode.PRESENT_DAY,
                    contentDescription = "Windy northern shoreline of Ilocos Norte"
                ),
                GalleryPhoto(
                    id = "dunes_beacon",
                    label = "Cape View",
                    eraBadge = "Coastal Geological Survey",
                    imageUrl = CAPE_BOJEADOR_URL,
                    drawableResId = R.drawable.img_cape_bojeador,
                    toneMode = ArchivalToneMode.SEPIA_LITHOGRAPH_1890,
                    contentDescription = "Coastal ridge overlooking the West Philippine Sea"
                )
            ),
            spatialSummary = "Stretching across 85 square kilometers where the Padsan River meets the West Philippine Sea, these wind-sculpted coastal dunes rise up to 30 meters high. Declared a National Geological Monument, the dunes double as a natural storm buffer and adventure landscape.",
            ilokanoIntro = "Naimbag nga aldaw! Daytoy dagiti Darat ti La Paz idiay Siudad ti Laoag.",
            audioDurationSeconds = 82,
            chronicleTitle = "Wind-Sculpted Dunes of the Padsan Delta",
            narrativeParagraphs = listOf(
                "Formed over millennia by volcanic sediment carried down the Padsan River and shaped inland by seasonal ocean winds, the La Paz Sand Dunes form one of Southeast Asia's most striking coastal desert ecosystems.",
                "Designated a National Geological Monument, the shifting crests protect inland farmlands from storm surges while hosting local sandboarding guides and cultural heritage trails."
            ),
            primaryCitations = listOf(
                "National Committee on Geological Sciences Monument Proclamation",
                "Laoag City Coastal Ecotourism Management Charter"
            ),
            structuralHighlights = listOf(
                ArchitecturalHighlight(
                    title = "30-Meter Aeolian Sand Crests",
                    description = "Continuously reshaped by dry Amihan and southwest Habagat sea breezes.",
                    iconName = "foundation"
                ),
                ArchitecturalHighlight(
                    title = "Natural Coastal Storm Buffer",
                    description = "85-square-kilometer sediment barrier shielding lowland Laoag barangays.",
                    iconName = "castle"
                )
            ),
            restorationTimeline = listOf(
                RestorationMilestone("1993", "Recognized as a protected geological landmark by national scientists."),
                RestorationMilestone("2012", "Community-led ecotourism trails and 4x4 safety zones established."),
                RestorationMilestone("2023–2025", "Dune flora stabilization and sunset ridge viewing decks added.")
            ),
            routeWaypoints = listOf(
                "Depart Laoag City Center northwest via Gilbert Bridge (3.2 km)",
                "Follow Barangay La Paz Coastal Access Road (5.3 km)",
                "Arrive at La Paz Sand Dunes Visitor Trailhead"
            )
        )
    )

    val quizQuestions: List<HeritageQuestion> = listOf(
        HeritageQuestion(
            id = "q1",
            landmarkId = "paoay_church",
            sourceCardLabel = "Based on: Paoay Church Card #01",
            question = "Which architectural style was specifically developed for Paoay Church to withstand destructive seismic activity?",
            options = listOf(
                QuizOption("A", "Gothic Revival", false),
                QuizOption("B", "Earthquake Baroque", true),
                QuizOption("C", "Renaissance Neoclassical", false),
                QuizOption("D", "Romanesque", false)
            ),
            correctExplanationTitle = "Correct — Earthquake Baroque",
            incorrectExplanationTitle = "Not quite — Earthquake Baroque is correct",
            explanationBody = "As highlighted in your scanned Paoay Church Attraction Card, Augustinian builders paired a low-slung nave with 24 massive coral-stone buttresses so the structure could flex and endure major Ilocos earthquakes."
        ),
        HeritageQuestion(
            id = "q2",
            landmarkId = "paoay_church",
            sourceCardLabel = "Based on: Paoay Church Card #01",
            question = "How many massive coral-stone buttresses reinforce the lateral walls of Saint Augustine Church in Paoay?",
            options = listOf(
                QuizOption("A", "12 buttresses", false),
                QuizOption("B", "18 buttresses", false),
                QuizOption("C", "24 buttresses", true),
                QuizOption("D", "32 buttresses", false)
            ),
            correctExplanationTitle = "Correct — 24 Volute Buttresses",
            incorrectExplanationTitle = "Not quite — 24 buttresses is correct",
            explanationBody = "Twenty-four volute buttresses—measuring up to 1.67 meters thick at their base—anchor the nave walls against seismic ground liquefaction."
        ),
        HeritageQuestion(
            id = "q3",
            landmarkId = "paoay_church",
            sourceCardLabel = "Based on: Paoay Church Card #01",
            question = "Why was Paoay Church's three-story coral-stone bell tower built detached from the main sanctuary?",
            options = listOf(
                QuizOption("A", "To prevent falling masonry from crushing the nave", true),
                QuizOption("B", "To leave room for a formal palace garden", false),
                QuizOption("C", "Because bells were forbidden inside parishes", false),
                QuizOption("D", "To house the municipal granary", false)
            ),
            correctExplanationTitle = "Correct — Seismic Sanctuary Protection",
            incorrectExplanationTitle = "Not quite — Preventing falling masonry is correct",
            explanationBody = "Separating the tall belfry from the church roof ensured that even if tremors toppled the tower, the main sanctuary and worshippers below remained safe."
        ),
        HeritageQuestion(
            id = "q4",
            landmarkId = "cape_bojeador",
            sourceCardLabel = "Based on: Burgos Card #02",
            question = "In what year was the historic Cape Bojeador Lighthouse in Burgos first illuminated for passing ships?",
            options = listOf(
                QuizOption("A", "1815", false),
                QuizOption("B", "1892", true),
                QuizOption("C", "1927", false),
                QuizOption("D", "1954", false)
            ),
            correctExplanationTitle = "Correct — March 30, 1892",
            incorrectExplanationTitle = "Not quite — 1892 is correct",
            explanationBody = "First lit on March 30, 1892 atop Vigia de Nagpartian hill, Cape Bojeador remains the highest active Spanish-era lighthouse in the Philippines."
        ),
        HeritageQuestion(
            id = "q5",
            landmarkId = "cape_bojeador",
            sourceCardLabel = "Based on: Burgos Card #02",
            question = "What optical technology was originally installed inside Cape Bojeador Lighthouse's bronze lantern pavilion?",
            options = listOf(
                QuizOption("A", "A Parisian first-order Fresnel lens", true),
                QuizOption("B", "An incandescent parabolic mirror", false),
                QuizOption("C", "A rotating mercury-vapor spotlight", false),
                QuizOption("D", "A sodium-arc railway beacon", false)
            ),
            correctExplanationTitle = "Correct — Parisian Fresnel Lens",
            incorrectExplanationTitle = "Not quite — Parisian Fresnel lens is correct",
            explanationBody = "Spanish maritime engineers imported a stepped Fresnel lens crafted in Paris to project intense light far across the northern Luzon shipping lanes."
        ),
        HeritageQuestion(
            id = "q6",
            landmarkId = "bangui_windmills",
            sourceCardLabel = "Based on: Bangui Card #03",
            question = "Which seasonal monsoon wind predominantly powers the twenty coastal turbines along Bangui Bay?",
            options = listOf(
                QuizOption("A", "Sierra Madre Foehn", false),
                QuizOption("B", "Northeast Amihan Monsoon", true),
                QuizOption("C", "Mindanao Trade Current", false),
                QuizOption("D", "Equatorial Doldrum Drift", false)
            ),
            correctExplanationTitle = "Correct — Northeast Amihan Monsoon",
            incorrectExplanationTitle = "Not quite — Northeast Amihan Monsoon is correct",
            explanationBody = "Bangui Bay's curved nine-kilometer shoreline catches uninterrupted ocean gusts from the northeast Amihan wind corridor."
        ),
        HeritageQuestion(
            id = "q7",
            landmarkId = "bangui_windmills",
            sourceCardLabel = "Based on: Bangui Card #03",
            question = "What landmark achievement did the Bangui Wind Farm accomplish when Phase I went online in 2005?",
            options = listOf(
                QuizOption("A", "Southeast Asia's first commercial wind farm", true),
                QuizOption("B", "The world's deepest offshore tidal plant", false),
                QuizOption("C", "Luzon's first geothermal steam turbine", false),
                QuizOption("D", "Asia's earliest solar-thermal canal", false)
            ),
            correctExplanationTitle = "Correct — Regional Clean-Energy Pioneer",
            incorrectExplanationTitle = "Not quite — Southeast Asia's first commercial wind farm is correct",
            explanationBody = "Energized in June 2005, Bangui's initial 15 turbines inaugurated utility-scale wind power generation in Southeast Asia."
        ),
        HeritageQuestion(
            id = "q8",
            landmarkId = "malacanang_north",
            sourceCardLabel = "Based on: Suba Card #04",
            question = "Which notable body of water borders the gardens and verandas of Malacañang of the North in Suba?",
            options = listOf(
                QuizOption("A", "Bangui Bay", false),
                QuizOption("B", "Padsan River Estuary", false),
                QuizOption("C", "Paoay Lake", true),
                QuizOption("D", "Abra River Gorge", false)
            ),
            correctExplanationTitle = "Correct — Paoay Lake",
            incorrectExplanationTitle = "Not quite — Paoay Lake is correct",
            explanationBody = "Built along the serene western shore of Paoay Lake, the heritage mansion is now a seven-gallery provincial museum."
        ),
        HeritageQuestion(
            id = "q9",
            landmarkId = "la_paz_dunes",
            sourceCardLabel = "Based on: Laoag Card #05",
            question = "Which river carries the volcanic sediment that forms the coastal desert of the La Paz Sand Dunes?",
            options = listOf(
                QuizOption("A", "Cagayan River", false),
                QuizOption("B", "Padsan River", true),
                QuizOption("C", "Pampanga River", false),
                QuizOption("D", "Bicol River", false)
            ),
            correctExplanationTitle = "Correct — Padsan River",
            incorrectExplanationTitle = "Not quite — Padsan River is correct",
            explanationBody = "Sand washed down the Padsan River delta into the West Philippine Sea is blown ashore by coastal winds to sculpt dunes up to 30 meters high."
        ),
        HeritageQuestion(
            id = "q10",
            landmarkId = "paoay_church",
            sourceCardLabel = "Based on: Paoay Church Card #01",
            question = "Which natural binder was traditionally mixed with lime by Ilocano artisans to strengthen Paoay Church's coral-stone mortar?",
            options = listOf(
                QuizOption("A", "Sugarcane juice", true),
                QuizOption("B", "Pine resin", false),
                QuizOption("C", "Coconut husk ash", false),
                QuizOption("D", "Bitumen tar", false)
            ),
            correctExplanationTitle = "Correct — Sugarcane-Juice Lime Mortar",
            incorrectExplanationTitle = "Not quite — Sugarcane juice is correct",
            explanationBody = "Ilocano masons blended slaked coral lime with fermented sugarcane juice to create an elastic, durable mortar capable of withstanding centuries of coastal humidity."
        )
    )

    fun findLandmark(id: String?): HeritageLandmark =
        landmarks.find { it.id == id } ?: landmarks.first()
}
