package com.example.data.seed

import com.example.data.model.AwarenessTip
import com.example.data.model.CyberAlert
import com.example.data.model.SafetyGuide

data class CyberSafetyTopic(
    val id: String,
    val title: String,
    val subtitle: String,
    val overview: String,
    val realWorldExample: String,
    val preventionSteps: List<String>
)

data class SocialMediaTopic(
    val id: String,
    val platformOrTopic: String,
    val riskSummary: String,
    val realWorldExample: String,
    val safetyRecommendations: List<String>
)

data class OnlineScamDetail(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val howItWorks: String,
    val warningSigns: List<String>,
    val realWorldExample: String,
    val preventionMethods: List<String>,
    val victimActionSteps: List<String>
)

data class UpiSafetySection(
    val id: String,
    val title: String,
    val summary: String,
    val keyRules: List<String>
)

object CyberSeedEducationalData {

    val cyberSafetyTopics: List<CyberSafetyTopic> = listOf(
        CyberSafetyTopic(
            id = "basics",
            title = "Cybersecurity Basics",
            subtitle = "Confidentiality, Integrity & Availability",
            overview = "Cybersecurity protects devices, networks, and personal data from unauthorized access, manipulation, or theft. Practicing basic cyber hygiene prevents over 80% of common consumer attacks.",
            realWorldExample = "A student leaves an unlocked laptop unattended in a campus library; an opportunistic attacker exports saved browser passwords in under 60 seconds.",
            preventionSteps = listOf(
                "Lock screens automatically after 30–60 seconds using biometrics or a strong PIN.",
                "Install OS and app security patches promptly to close known vulnerabilities.",
                "Download apps exclusively from Google Play Protect verified sources.",
                "Back up critical academic and personal files using encrypted cloud or offline storage."
            )
        ),
        CyberSafetyTopic(
            id = "phishing",
            title = "Phishing Attacks",
            subtitle = "Deceptive emails, SMS (smishing), and voice calls (vishing)",
            overview = "Phishing uses urgent or authoritative impersonation to trick victims into revealing passwords, OTPs, or card details on lookalike web pages.",
            realWorldExample = "An SMS claiming 'Your bank KYC expires tonight—click bit.ly/kyc-update' leads to a cloned banking login page that captures credentials and OTPs.",
            preventionSteps = listOf(
                "Inspect the full sender domain rather than the display name.",
                "Never log in via links inside unexpected SMS, WhatsApp, or email messages.",
                "Bookmark official bank and college portals and type URLs directly.",
                "Treat artificial urgency ('account blocked in 2 hours') as a primary red flag."
            )
        ),
        CyberSafetyTopic(
            id = "malware",
            title = "Malware & Ransomware",
            subtitle = "Trojans, spyware, stalkerware & file encryption",
            overview = "Malicious software enters devices through pirated APKs, malicious attachments, or drive-by downloads, stealing credentials or locking files for ransom.",
            realWorldExample = "Installing a cracked 'free premium' APK grants Accessibility permission, allowing banking trojans to read OTPs and overlay fake login screens.",
            preventionSteps = listOf(
                "Never install APK files shared over WhatsApp, Telegram, or unknown websites.",
                "Audit Accessibility and Device Admin permissions regularly in Android Settings.",
                "Keep Google Play Protect enabled and scan new apps before opening.",
                "Maintain offline backups so ransomware cannot hold your files hostage."
            )
        ),
        CyberSafetyTopic(
            id = "identity_theft",
            title = "Identity Theft",
            subtitle = "Aadhaar, PAN, passport & SIM-swap abuse",
            overview = "Identity theft occurs when criminals obtain your government IDs, date of birth, or SIM card to open fraudulent loans, credit cards, or digital wallets in your name.",
            realWorldExample = "Scammers obtain a photocopy of an ID submitted to an unverified rental listing and use it with forged selfies to activate mobile postpaid SIMs and micro-loans.",
            preventionSteps = listOf(
                "Use masked Aadhaar / watermarked ID copies noting purpose and date when sharing.",
                "Lock Aadhaar biometrics via the official mAadhaar app when not actively verifying.",
                "Monitor your credit report periodically for unfamiliar loan inquiries.",
                "Contact your telecom provider immediately if your SIM suddenly loses signal ('No Service')."
            )
        ),
        CyberSafetyTopic(
            id = "hacking",
            title = "Hacking Awareness",
            subtitle = "Credential stuffing, brute force & session hijacking",
            overview = "Attackers rarely 'break encryption'—they exploit reused passwords leaked from third-party breaches, misconfigured cloud accounts, or unpatched software.",
            realWorldExample = "A user reuses the same password across a gaming forum and their primary email. When the forum leaks, automated bots hijack the email and reset banking logins.",
            preventionSteps = listOf(
                "Use a unique, 12+ character passphrase for every single online account.",
                "Review active login sessions in Google, Instagram, and email settings monthly.",
                "Log out of shared or lab computers and never click 'Save Password' on public PCs.",
                "Enable login alerts so unfamiliar sign-ins notify you instantly."
            )
        ),
        CyberSafetyTopic(
            id = "privacy",
            title = "Online Privacy",
            subtitle = "App permissions, trackers & data minimization",
            overview = "Over-privileged mobile apps silently harvest contacts, precise GPS coordinates, microphone audio, and clipboard contents for profiling or resale.",
            realWorldExample = "A free flashlight or wallpaper app requests Contacts and Read SMS permissions, uploading user phonebooks to spam networks.",
            preventionSteps = listOf(
                "Grant camera, microphone, and location access as 'While using the app' only.",
                "Use Android's Photo Picker instead of granting full media library access.",
                "Disable personalized ad tracking in Android Privacy settings.",
                "Audit and uninstall unused apps every month."
            )
        ),
        CyberSafetyTopic(
            id = "safe_browsing",
            title = "Safe Browsing",
            subtitle = "HTTPS verification, DNS & malicious redirects",
            overview = "Safe browsing habits protect you from fake download buttons, homograph lookalike domains (like paypa1.com), and unencrypted login pages.",
            realWorldExample = "Searching 'customer care number' displays a paid malicious ad at the top of search results directing callers to a fraudster's call center.",
            preventionSteps = listOf(
                "Verify the padlock icon and exact domain spelling before entering any data.",
                "Avoid clicking 'Sponsored' ad results for banking or customer support numbers.",
                "Enable Chrome Enhanced Safe Browsing and Private DNS (e.g., dns.google or Cloudflare).",
                "Close pop-ups claiming 'Your phone has 5 viruses—download cleaner now!'"
            )
        ),
        CyberSafetyTopic(
            id = "wifi",
            title = "Secure Wi-Fi Usage",
            subtitle = "Public hotspots, Evil Twin APs & home router hardening",
            overview = "Free airport, cafe, or hotel Wi-Fi networks allow attackers on the same network to sniff unencrypted traffic or host fake 'Evil Twin' hotspots.",
            realWorldExample = "A traveler connects to 'Free_Airport_WiFi_5G' created by an attacker's laptop, which intercepts session cookies and serves fake login prompts.",
            preventionSteps = listOf(
                "Never perform UPI, net banking, or shopping transactions on public Wi-Fi; switch to mobile data.",
                "Turn off 'Auto-connect to open networks' in Android Wi-Fi settings.",
                "Use a reputable VPN if you must work over untrusted public networks.",
                "Change default admin passwords and enable WPA2/WPA3 on your home router."
            )
        ),
        CyberSafetyTopic(
            id = "data_protection",
            title = "Data Protection",
            subtitle = "Device encryption, cloud security & safe disposal",
            overview = "Protecting sensitive documents ensures that even if a device is lost, stolen, or sold, personal photos, financial records, and college documents remain unreadable.",
            realWorldExample = "Selling an old smartphone after deleting apps manually (without a full factory reset) leaves cached thumbnails and WhatsApp databases recoverable.",
            preventionSteps = listOf(
                "Verify full-disk encryption is active (standard on modern Android with a lock screen PIN).",
                "Never store passwords, ATM PINs, or CVVs in plain-text notes or screenshots.",
                "Before selling or recycling a device, sign out of Google/accounts and perform a factory reset.",
                "Encrypt sensitive PDFs before emailing them."
            )
        ),
        CyberSafetyTopic(
            id = "two_fa",
            title = "Two-Factor Authentication (2FA)",
            subtitle = "Authenticator apps & hardware passkeys vs SMS",
            overview = "2FA requires a second proof of identity beyond your password. Even if an attacker steals your password, they cannot access your account without the second factor.",
            realWorldExample = "When a phishing link captures a user's email password, an authenticator-app prompt blocks the attacker from completing sign-in from another city.",
            preventionSteps = listOf(
                "Enable 2FA on Google, WhatsApp (Two-Step Verification PIN), Instagram, and banking apps.",
                "Prefer Authenticator apps (TOTP) or Passkeys over SMS OTPs whenever offered.",
                "Store 2FA backup recovery codes offline in a secure place—never in public cloud notes.",
                "Never approve an unexpected 2FA push prompt ('MFA fatigue attack')."
            )
        )
    )

    val socialMediaTopics: List<SocialMediaTopic> = listOf(
        SocialMediaTopic(
            id = "instagram",
            platformOrTopic = "Instagram Security",
            riskSummary = "Fake copyright violation DMs, brand-collab phishing links, and account takeover via stolen login codes.",
            realWorldExample = "An attacker sends a DM: 'Your account violates copyright and will be deleted in 24h—appeal here', stealing the user's password and changing the recovery email.",
            safetyRecommendations = listOf(
                "Enable Two-Factor Authentication via an Authenticator app in Accounts Center.",
                "Check 'Emails from Instagram' inside Settings before trusting any security alert.",
                "Set your account to Private if you share personal campus or family photos.",
                "Restrict who can tag you or add you to group chats."
            )
        ),
        SocialMediaTopic(
            id = "facebook",
            platformOrTopic = "Facebook Privacy",
            riskSummary = "Profile cloning, overshared birthday/hometown details used for security-question guessing, and malicious quiz apps.",
            realWorldExample = "Scammers copy a user's public profile photo and friends list, create a duplicate profile, and message friends asking for urgent medical UPI transfers.",
            safetyRecommendations = listOf(
                "Enable 'Lock Profile' or restrict past and future posts to 'Friends' only.",
                "Hide your friends list, birth year, and phone number from public view.",
                "Review 'Apps and Websites' connected to Facebook and remove third-party quiz/game permissions.",
                "Turn on Login Alerts for unrecognized browsers."
            )
        ),
        SocialMediaTopic(
            id = "whatsapp",
            platformOrTopic = "WhatsApp Security",
            riskSummary = "6-digit registration code hijacking, malicious APK forwards ('wedding invite.apk'), and linked-device spying.",
            realWorldExample = "A scammer pretends to be a friend who 'accidentally sent my 6-digit code to your number' and tricks the victim into forwarding the WhatsApp verification OTP.",
            safetyRecommendations = listOf(
                "Enable Two-Step Verification (6-digit PIN + recovery email) in WhatsApp Account settings.",
                "Never share your 6-digit SMS registration code with anyone—even close friends.",
                "Check Settings > Linked Devices weekly and log out unknown sessions.",
                "Set Profile Photo, About, and Groups privacy to 'My Contacts' and enable 'Silence unknown callers'."
            )
        ),
        SocialMediaTopic(
            id = "social_engineering",
            platformOrTopic = "Social Engineering",
            riskSummary = "Psychological manipulation exploiting trust, fear, authority, or curiosity to bypass technical defenses.",
            realWorldExample = "An attacker impersonating an IT helpdesk calls an employee during lunch rush and persuades them to read a password reset code aloud.",
            safetyRecommendations = listOf(
                "Pause and verify unexpected urgent requests via an independent phone call.",
                "Verify identity through a separate trusted channel before sending money or data.",
                "Remember: legitimate support never asks for your password, PIN, or OTP."
            )
        ),
        SocialMediaTopic(
            id = "fake_profiles",
            platformOrTopic = "Fake Profiles & Impersonation",
            riskSummary = "Catfishing, romance scams, and fake recruiter or celebrity accounts designed to extract money or blackmail material.",
            realWorldExample = "A newly created profile with stolen photos builds emotional trust over 3 weeks, then requests gift cards or emergency funds for customs clearance.",
            safetyRecommendations = listOf(
                "Inspect account creation date, mutual connections, and engagement consistency.",
                "Use reverse image search before trusting unfamiliar online acquaintances.",
                "Never share intimate photos or financial details with unverified contacts."
            )
        ),
        SocialMediaTopic(
            id = "cyberbullying",
            platformOrTopic = "Cyberbullying",
            riskSummary = "Targeted mockery, doxxing, exclusion, or spreading rumors online to intimidate victims.",
            realWorldExample = "Classmates create an anonymous meme page targeting a student and circulate edited photos across group chats.",
            safetyRecommendations = listOf(
                "Do not retaliate or engage with trolls; take timestamped screenshots as evidence.",
                "Use Mute, Restrict, Block, and Report tools immediately.",
                "Confide in trusted family, campus counselors, or cybercrime helplines if threats escalate."
            )
        ),
        SocialMediaTopic(
            id = "account_hacking",
            platformOrTopic = "Account Hacking Recovery",
            riskSummary = "Attackers immediately change password, phone, and recovery email after compromise to lock out the real owner.",
            realWorldExample = "After clicking a fake 'Vote for my entry' link, a user's Instagram account starts posting crypto giveaway scams to all followers.",
            safetyRecommendations = listOf(
                "Use official platform 'My account was hacked' recovery flows immediately.",
                "Change your primary email password first if it shares credentials with social accounts.",
                "Warn friends on another channel so they do not fall for scam posts from your hijacked profile."
            )
        ),
        SocialMediaTopic(
            id = "privacy_settings",
            platformOrTopic = "Privacy Settings Hardening",
            riskSummary = "Default social media settings often maximize discoverability, indexing your profile on search engines and ad networks.",
            realWorldExample = "Leaving 'Allow search engines to link to your profile' enabled exposes personal posts to anyone searching your name.",
            safetyRecommendations = listOf(
                "Disable location tagging on posts uploaded from home or regular hangout spots.",
                "Turn off 'Search by phone number / email' where supported.",
                "Audit tagged photos before they appear on your timeline."
            )
        ),
        SocialMediaTopic(
            id = "online_harassment",
            platformOrTopic = "Online Harassment & Sextortion",
            riskSummary = "Blackmailers record video calls or threaten to share manipulated images unless ransom is paid.",
            realWorldExample = "An unknown video call displays explicit footage for 3 seconds, records the victim's face, and demands money to prevent sending it to contacts.",
            safetyRecommendations = listOf(
                "Never accept video calls from unknown numbers and lock down your follower/contact lists.",
                "Never pay blackmailers—payment almost always triggers further demands.",
                "Preserve screenshots/URLs, block the account, and report immediately to cybercrime.gov.in (women/children cybercrime cell) or call 1930."
            )
        )
    )

    val onlineScams: List<OnlineScamDetail> = listOf(
        OnlineScamDetail(
            id = "scam_phishing",
            title = "Phishing Scams",
            category = "Identity & Credentials",
            description = "Fraudulent emails, SMS, or websites impersonating trusted banks, telecoms, or government portals to steal logins and financial credentials.",
            howItWorks = "Attackers send bulk messages with a spoofed sender name and shortened URL pointing to an identical clone of a legitimate portal. Entered credentials and OTPs are captured in real time.",
            warningSigns = listOf("Misspelled domains (e.g., sbi-kyc-help.xyz)", "Urgent threats of account suspension", "Requests for CVV, ATM PIN, or password"),
            realWorldExample = "An SMS states 'Your electricity will be disconnected at 9 PM tonight due to unverified bill—update via link.'",
            preventionMethods = listOf("Visit official websites by typing the URL directly.", "Verify domain endings (.gov.in, official bank domains).", "Never enter OTPs on links received via SMS or WhatsApp."),
            victimActionSteps = listOf("Immediately change passwords on affected accounts.", "Contact your bank to freeze internet banking or cards.", "Report the phishing URL and incident on cybercrime.gov.in.")
        ),
        OnlineScamDetail(
            id = "scam_otp",
            title = "OTP Scams",
            category = "Authentication Fraud",
            description = "Social engineering schemes where criminals trick victims into reading or forwarding a One-Time Password.",
            howItWorks = "A caller poses as a bank agent, courier, or friend and claims they need the 6-digit code just sent to your phone to 'cancel a charge' or 'verify delivery'. Actually, they triggered a transaction or account reset.",
            warningSigns = listOf("Caller asks for a 4- or 6-digit code on your SMS", "Pretext of cancelling an unauthorized transaction", "High-pressure fast talking"),
            realWorldExample = "A fraudster says 'I sent ₹5,000 by mistake; tell me the OTP to reverse it'—using the OTP to authorize a wallet transfer out of your account.",
            preventionMethods = listOf("Read the entire SMS body carefully—OTPs state what action they authorize.", "Never share any OTP verbally or over chat.", "End calls immediately if someone asks for an OTP."),
            victimActionSteps = listOf("Call 1930 within the golden hour to freeze fraudulent fund movement.", "Block the compromised card/UPI ID immediately in your banking app.", "File a complaint on cybercrime.gov.in with call logs and transaction IDs.")
        ),
        OnlineScamDetail(
            id = "scam_lottery",
            title = "Lottery & Prize Scams",
            category = "Advance-Fee Fraud",
            description = "Messages claiming you won a cash prize, car, or international lottery you never entered, requiring 'processing fees' or 'taxes' upfront.",
            howItWorks = "Victims receive congratulations via WhatsApp or email with fake official seals. Each payment for 'registration', 'GST', or 'customs' leads to another larger fee demand.",
            warningSigns = listOf("Winning a contest you never joined", "Asking you to pay money to receive prize money", "Personal Gmail/WhatsApp numbers used as 'official claims desk'"),
            realWorldExample = "A WhatsApp message displaying a fake KBC or telecom logo claims you won ₹25 lakh and asks for ₹12,500 'tax deposit'.",
            preventionMethods = listOf("Legitimate prizes never require advance processing fees via UPI or gift cards.", "Block and report unsolicited prize messages.", "Never share bank details to 'receive' prize money."),
            victimActionSteps = listOf("Stop sending any additional money immediately.", "Save chat screenshots, UPI IDs, and bank transfer references.", "Report immediately via 1930 and cybercrime.gov.in.")
        ),
        OnlineScamDetail(
            id = "scam_job",
            title = "Job Offer & Task Scams",
            category = "Employment Fraud",
            description = "Fake part-time work-from-home offers, liking YouTube/Instagram posts for quick money, or bogus MNC interview deposits.",
            howItWorks = "Scammers pay small amounts (₹150–₹500) for initial simple tasks to build trust, then invite victims into Telegram 'VIP prepaid task' groups requiring hefty deposits that are never returned.",
            warningSigns = listOf("Unsolicited WhatsApp/Telegram job offers paying thousands daily", "Asking for registration, laptop, or 'merchant task' deposits", "Interviews conducted solely over chat without official corporate email"),
            realWorldExample = "A college student receives a Telegram link to 'rate hotels for ₹5,000/day', deposits ₹30,000 for a 'locked combo task', and gets blocked.",
            preventionMethods = listOf("Never pay money to get a job or unlock earned wages.", "Verify job postings on the company's official careers page.", "Ignore unsolicited Telegram 'easy earning' channels."),
            victimActionSteps = listOf("Cease all deposits immediately; do not pay 'withdrawal unlock' fees.", "Preserve Telegram handles, bank accounts, and UTR numbers.", "Report on 1930 and cybercrime.gov.in right away.")
        ),
        OnlineScamDetail(
            id = "scam_investment",
            title = "Investment & Crypto Scams",
            category = "Financial Fraud",
            description = "Fraudulent trading apps, fake stock-tip WhatsApp groups, and Ponzi schemes promising guaranteed high returns.",
            howItWorks = "Victims are added to WhatsApp groups featuring fake 'market professors' and bot members bragging about profits. Victims download an unlisted trading APK showing fabricated profits until they try to withdraw.",
            warningSigns = listOf("Guaranteed 20%–50% monthly returns", "Trading apps installed via APK links instead of Play Store", "Pressure to transfer funds to personal/unrelated mule bank accounts"),
            realWorldExample = "An Instagram ad leads to a fake stock trading app where ₹2 lakh grows to ₹8 lakh on screen, then demands ₹1.5 lakh 'capital gains tax' to withdraw.",
            preventionMethods = listOf("Verify SEBI registration for stock/mutual fund advisors.", "Remember: high guaranteed returns with zero risk do not exist.", "Only invest through regulated, Play Store-verified brokerage apps."),
            victimActionSteps = listOf("Do not pay any 'withdrawal tax' or 'account unfreeze' fee.", "Uninstall the suspicious APK and run a security scan.", "Call 1930 and lodge a detailed cybercrime.gov.in complaint.")
        ),
        OnlineScamDetail(
            id = "scam_loan",
            title = "Instant Loan App Scams",
            category = "Extortion & Lending Fraud",
            description = "Predatory unauthorized loan apps offering instant cash without paperwork, then extorting borrowers using stolen contacts and photos.",
            howItWorks = "On install, the app demands Contacts, Gallery, and Call Log permissions. Even if the loan is repaid or rejected, operators harass the victim's contacts with morphed images.",
            warningSigns = listOf("No RBI-registered NBFC partner disclosed", "App distributed outside official app stores or demanding Gallery/Contacts", "7-day repayment cycles with exorbitant hidden fees"),
            realWorldExample = "A user borrows ₹5,000, receives ₹3,200 after deductions, and faces threatening calls to family members on Day 5 demanding ₹12,000.",
            preventionMethods = listOf("Borrow only from RBI-regulated banks and verified NBFC apps.", "Deny Contacts and Photo Gallery permissions to financial apps.", "Read reviews and check the lender's official website."),
            victimActionSteps = listOf("Do not give in to repeated extortion payments.", "Warn contacts not to respond to unknown harassing messages.", "Report the app and extortion numbers to 1930, cybercrime.gov.in, and RBI Sachet.")
        ),
        OnlineScamDetail(
            id = "scam_shopping",
            title = "Online Shopping Scams",
            category = "E-Commerce Fraud",
            description = "Fake e-commerce sites and social media stores advertising branded electronics or clothing at 80% discounts.",
            howItWorks = "Ads on social media direct shoppers to slick storefronts accepting prepaid UPI payments only. Victims receive nothing, a stone/brick box, or counterfeit goods.",
            warningSigns = listOf("Unbelievably low prices (e.g., flagship phone for ₹4,999)", "No Cash-on-Delivery option or return policy", "Recently registered domain with copied customer reviews"),
            realWorldExample = "A shopper pays ₹2,499 via UPI on a pop-up Instagram store for branded sneakers; the site vanishes 48 hours later.",
            preventionMethods = listOf("Shop on established marketplaces or verified brand websites.", "Use Cash on Delivery or protected credit cards for unfamiliar stores.", "Search '[website name] scam review' before paying."),
            victimActionSteps = listOf("Save order confirmation, ad screenshot, and UPI UTR ID.", "Dispute the transaction with your bank/payment app if applicable.", "Report the fraudulent website on cybercrime.gov.in and consumer helplines.")
        ),
        OnlineScamDetail(
            id = "scam_customercare",
            title = "Fake Customer Care Scams",
            category = "Tech Support & Remote Access",
            description = "Scammers plant fake helpline numbers on Google Maps, search ads, and social replies to intercept callers seeking refund help.",
            howItWorks = "When a victim calls the fake number, the fraudster pretends to process a refund by asking them to install screen-sharing apps (AnyDesk, TeamViewer) or enter UPI PINs.",
            warningSigns = listOf("Mobile numbers (10-digit) listed as bank/airline customer support", "Support agent asks you to download remote-access apps", "Support agent asks you to scan a QR or approve a ₹1 verification transfer"),
            realWorldExample = "A user searches 'food delivery refund helpline', calls a sponsored number, and is tricked into sharing their screen while entering their UPI PIN.",
            preventionMethods = listOf("Only use customer care numbers listed inside the official app or website.", "Never install screen-sharing apps during a support call.", "Remember: receiving a refund NEVER requires entering your UPI PIN."),
            victimActionSteps = listOf("Disconnect the call and uninstall any remote-access app immediately.", "Call 1930 and freeze your bank/UPI account.", "Change banking passwords and report at cybercrime.gov.in.")
        ),
        OnlineScamDetail(
            id = "scam_qr",
            title = "QR Code Scams",
            category = "Digital Payment Fraud",
            description = "Criminals send QR codes claiming you must scan them to receive money for second-hand goods or refunds.",
            howItWorks = "Scanning a payment QR code ALWAYS initiates an outgoing payment—never an incoming credit. Scammers disguise the amount or trick victims into entering their UPI PIN.",
            warningSigns = listOf("Buyer on OLX/Facebook Marketplace insists on sending a QR code to pay you", "QR code received via WhatsApp to 'claim cashback'", "Prompt asking for your UPI PIN to receive funds"),
            realWorldExample = "A student selling a study desk online scans a buyer's 'payment QR' and enters their UPI PIN, losing ₹15,000 instead of receiving it.",
            preventionMethods = listOf("NEVER scan a QR code or enter a UPI PIN to receive money.", "Read the app screen: it clearly shows 'Paying' vs 'Receiving'.", "Only show YOUR QR code to someone paying you."),
            victimActionSteps = listOf("Take screenshots of the QR, chat, and UPI transaction ID.", "Call 1930 immediately to request a lien on the recipient account.", "Submit a complaint on cybercrime.gov.in.")
        ),
        OnlineScamDetail(
            id = "scam_upi",
            title = "UPI Collect Request Scams",
            category = "Digital Payment Fraud",
            description = "Fraudsters send deceptive 'Collect Money' requests disguised with names like 'Cashback Credited' or 'Refund Approved'.",
            howItWorks = "Instead of sending money, the scammer sends a collect request. If the victim carelessly taps 'Pay' and enters their UPI PIN, money leaves their bank account.",
            warningSigns = listOf("Notification says 'Requested money from you' with an 'Approve/Pay' button", "Sender name reads 'Refund Desk' or 'Prize Claim'", "Being asked for UPI PIN while expecting incoming cash"),
            realWorldExample = "A fraudster sends a ₹9,999 collect request labeled 'Click Pay & Enter PIN to receive ₹9,999 refund'.",
            preventionMethods = listOf("Decline any unexpected UPI collect requests immediately.", "Remember the golden rule: UPI PIN is ONLY for sending money.", "Check the transaction direction before entering your PIN."),
            victimActionSteps = listOf("Call 1930 immediately with the UPI transaction reference (UTR).", "Notify your bank's fraud helpline to freeze the destination account.", "File an official report at cybercrime.gov.in.")
        ),
        OnlineScamDetail(
            id = "scam_delivery",
            title = "Fake Delivery Messages",
            category = "Smishing & Parcel Fraud",
            description = "SMS or WhatsApp alerts claiming a parcel is stuck due to an incomplete address or small ₹10 customs/redelivery fee.",
            howItWorks = "Clicking the link opens a fake courier page asking for a ₹10–₹50 card payment. Once card details and OTP are submitted, attackers drain large sums or enroll international subscriptions.",
            warningSigns = listOf("Shortened URLs pretending to be India Post, BlueDart, or FedEx", "Requests for small card/UPI verification fees for a parcel you didn't order", "Threats that package will be returned in 12 hours"),
            realWorldExample = "An SMS 'IndiaPost: Your parcel failed delivery, update address + pay ₹15 at indiapost-track.top' steals debit card CVV and OTP.",
            preventionMethods = listOf("Track parcels only inside the shopping app or official courier website.", "Be skeptical of unexpected parcel notices.", "Disable international transactions on debit cards unless needed."),
            victimActionSteps = listOf("Block the entered debit/credit card immediately.", "Call 1930 and alert your bank about unauthorized charges.", "Report the phishing SMS on Chakshu (Sanchar Saathi) and cybercrime.gov.in.")
        ),
        OnlineScamDetail(
            id = "scam_social",
            title = "Social Media Impersonation Scams",
            category = "Social Engineering",
            description = "Hijacked or cloned accounts of friends, professors, or bosses messaging urgently for emergency UPI transfers.",
            howItWorks = "Attackers compromise or clone a known contact's profile and send realistic DMs ('Hospital emergency, my UPI limit is full, send ₹10,000, I'll return tonight').",
            warningSigns = listOf("Urgent financial request over DM or WhatsApp from a friend", "UPI ID belongs to a completely different stranger's name", "Friend refuses a quick voice call citing 'bad network' or 'in a meeting'"),
            realWorldExample = "A cloned Instagram account of a classmate asks 20 followers for ₹4,000 urgent train ticket help.",
            preventionMethods = listOf("Always call the person directly on their saved phone number before sending money.", "Verify that the beneficiary name in the UPI app matches your friend.", "Report and alert mutual friends about cloned profiles."),
            victimActionSteps = listOf("Call 1930 immediately if you transferred money.", "Inform the real person that their account is cloned or compromised.", "Report the scam handle on the social platform and cybercrime.gov.in.")
        )
    )

    val upiSafetySections: List<UpiSafetySection> = listOf(
        UpiSafetySection(
            id = "upi_core",
            title = "Core UPI Safety Rules",
            summary = "UPI is fast and irreversible once authorized with your PIN. Treat your UPI PIN like physical cash vault keys.",
            keyRules = listOf(
                "Receiving money NEVER requires entering your UPI PIN or scanning a QR code.",
                "Always verify the verified banking name displayed before hitting Pay.",
                "Set sensible daily UPI transaction limits inside your banking app."
            )
        ),
        UpiSafetySection(
            id = "gpay_phonepe_paytm",
            title = "Google Pay, PhonePe & Paytm Awareness",
            summary = "Protect your primary payment apps from hijack, rogue notifications, and deceptive collect requests.",
            keyRules = listOf(
                "Lock payment apps with dedicated biometric/device PIN authentication.",
                "Never approve unknown 'Collect Requests' even if the message says 'Refund' or 'Cashback'.",
                "Use official in-app Help & Support only—never Google search numbers."
            )
        ),
        UpiSafetySection(
            id = "atm_card",
            title = "ATM, Debit & Credit Card Safety",
            summary = "Physical skimmers, shoulder-surfing, and online CVV theft remain major financial fraud vectors.",
            keyRules = listOf(
                "Cover the ATM keypad with your hand while entering your PIN and inspect card slots for loose attachments.",
                "Never share card number, expiry date, CVV, or card OTP with anyone.",
                "Disable unused international, contactless, or online card channels via your bank app."
            )
        ),
        UpiSafetySection(
            id = "otp_pin",
            title = "OTP & PIN Protection",
            summary = "Banks, RBI, NPCI, and police NEVER ask for your OTP, UPI PIN, ATM PIN, or net-banking password.",
            keyRules = listOf(
                "Do not save PINs or passwords in phone notes or screenshots.",
                "Read transaction alerts carefully; immediately report unfamiliar debits.",
                "Do not enable SMS forwarding apps or unverified notification-reading permissions."
            )
        ),
        UpiSafetySection(
            id = "qr_collect_screenshare",
            title = "QR Code, Payment Request & Screen-Sharing Scams",
            summary = "Screen-sharing apps like AnyDesk, TeamViewer, or QuickSupport allow fraudsters to view OTPs and guide you into draining accounts.",
            keyRules = listOf(
                "Never install remote-access or screen-sharing apps on a stranger's or 'bank agent's' instructions.",
                "If someone sends a QR code claiming they are paying you, close the chat immediately.",
                "Decline and block spam UPI payment requests."
            )
        )
    )

    val defaultAwarenessTips: List<AwarenessTip> = listOf(
        AwarenessTip(id = "tip_1", title = "Never share your OTP with anyone", description = "One-Time Passwords authorize logins and money transfers. Banks, support agents, and police never ask for your OTP.", category = "Authentication", priority = 1L),
        AwarenessTip(id = "tip_2", title = "Use strong and unique passwords", description = "Use at least 12 characters mixing uppercase, lowercase, numbers, and symbols—never reuse passwords across accounts.", category = "Passwords", priority = 2L),
        AwarenessTip(id = "tip_3", title = "Enable two-factor authentication (2FA)", description = "Protect email, social media, and banking apps with an Authenticator app or hardware passkey whenever possible.", category = "Authentication", priority = 3L),
        AwarenessTip(id = "tip_4", title = "Avoid clicking unknown links", description = "Shortened or urgent links in SMS, WhatsApp, and email often lead to phishing clones or malicious APK downloads.", category = "Phishing", priority = 4L),
        AwarenessTip(id = "tip_5", title = "Never share your UPI PIN", description = "Your UPI PIN is only needed to send money. Receiving money or refunds never requires entering your UPI PIN.", category = "UPI & Banking", priority = 5L),
        AwarenessTip(id = "tip_6", title = "Verify suspicious messages independently", description = "Pause before acting on urgent bank, courier, or friend messages—call official numbers or your friend directly.", category = "Social Engineering", priority = 6L),
        AwarenessTip(id = "tip_7", title = "Avoid public Wi-Fi for banking", description = "Public Wi-Fi hotspots can be intercepted. Always switch to mobile data for UPI, net banking, or shopping.", category = "Network Safety", priority = 7L),
        AwarenessTip(id = "tip_8", title = "Keep applications and OS updated", description = "Security updates patch critical vulnerabilities used by malware and spyware. Enable automatic Play Store updates.", category = "Device Hygiene", priority = 8L),
        AwarenessTip(id = "tip_9", title = "Do not trust unknown investment offers", description = "Avoid Telegram/WhatsApp trading groups promising guaranteed high returns or asking you to install outside APKs.", category = "Scam Prevention", priority = 9L),
        AwarenessTip(id = "tip_10", title = "Report online financial fraud immediately", description = "Call National Cybercrime Helpline 1930 within the golden hour and file a report at https://cybercrime.gov.in.", category = "Incident Response", priority = 10L)
    )

    val defaultSafetyGuides: List<SafetyGuide> = listOf(
        SafetyGuide(
            id = "guide_upi_golden_hour",
            title = "The Golden Hour Guide: Responding to Financial Cyber Fraud",
            summary = "Step-by-step emergency checklist for the first 60 minutes after a UPI, card, or net-banking scam.",
            content = "1. Call 1930 immediately (National Cybercrime Helpline) before scammers move funds across mule accounts.\n\n2. Keep ready: Transaction UTR/reference number, date & time, amount lost, recipient UPI ID/account number, and your bank details.\n\n3. Freeze your compromised card, UPI ID, or net banking inside your official bank app or bank's 24x7 toll-free helpline.\n\n4. File an official complaint at https://cybercrime.gov.in and save your acknowledgement number.\n\n5. Preserve all SMS, call logs, WhatsApp chats, and payment screenshots without editing.",
            category = "UPI & Banking",
            readTimeMinutes = 4L
        ),
        SafetyGuide(
            id = "guide_phishing_defense",
            title = "Spotting Sophisticated Phishing & Smishing Attacks",
            summary = "Learn how attackers craft lookalike domains, urgent SMS traps, and fake KYC warnings.",
            content = "Attackers rely on two triggers: urgency and authority. Watch for messages threatening SIM deactivation, electricity disconnection, bank KYC freeze, or parcel cancellation.\n\nInspect the actual domain carefully: 'sbi.co.in' is genuine, whereas 'sbi-kyc-verify.com' or 'bit.ly/sbi-help' is deceptive.\n\nNever install .apk files sent over messaging apps for KYC updates or wedding invitations. Official banks update KYC only inside verified apps or branches.",
            category = "Cyber Safety",
            readTimeMinutes = 5L
        ),
        SafetyGuide(
            id = "guide_social_lockdown",
            title = "Complete Social Media & WhatsApp Privacy Lockdown",
            summary = "Harden Instagram, Facebook, and WhatsApp against impersonation, hijacking, and harassment.",
            content = "1. WhatsApp: Turn on Two-Step Verification PIN, hide Last Seen & Profile Photo from strangers, set Groups to 'My Contacts', and check Linked Devices weekly.\n\n2. Instagram: Switch to Authenticator-app 2FA (not just SMS), audit 'Login Activity', and ignore copyright-ban DMs.\n\n3. Facebook: Lock your profile, hide your friends list and birth year, and revoke unused third-party app integrations.\n\n4. Never accept video calls from unknown numbers to stay safe from sextortion traps.",
            category = "Social Media",
            readTimeMinutes = 6L
        ),
        SafetyGuide(
            id = "guide_device_hygiene",
            title = "Android Device & Password Hygiene Blueprint",
            summary = "Build unbreakable passphrases, manage app permissions, and eliminate spyware risks.",
            content = "Use unique 12+ character passphrases for email, banking, and social accounts. Your primary email is the master key to all password resets—protect it with 2FA first.\n\nAudit Android Settings > Privacy > Permission Manager monthly. Revoke SMS, Accessibility, and Location permissions from apps that do not strictly require them.\n\nNever side-load cracked apps or unverified APKs, and enable Google Play Protect.",
            category = "Password & Device",
            readTimeMinutes = 4L
        )
    )

    val defaultCyberAlerts: List<CyberAlert> = listOf(
        CyberAlert(
            id = "alert_qr_marketplace",
            title = "Active Alert: Fake Marketplace Buyer QR Scams",
            description = "Fraudsters posing as buyers on classifieds apps send QR codes claiming you must scan and enter your UPI PIN to receive payment. Never enter your PIN to receive money.",
            severity = "Critical",
            category = "UPI & Banking"
        ),
        CyberAlert(
            id = "alert_parcel_smishing",
            title = "Surge in Fake Courier & India Post SMS Links",
            description = "Messages claiming a parcel is held for address verification or a ₹15 fee lead to card-harvesting sites. Track deliveries only on official merchant apps.",
            severity = "High",
            category = "Phishing"
        ),
        CyberAlert(
            id = "alert_telegram_task",
            title = "Prepaid Telegram 'Like & Rate' Task Fraud",
            description = "Scammers pay small bonuses initially, then demand large deposits for 'VIP tasks'. Report suspicious task groups and never pay to earn wages.",
            severity = "High",
            category = "Job Scams"
        )
    )
}
