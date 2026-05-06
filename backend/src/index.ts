import express from 'express';
import cors from 'cors';
import dotenv from 'dotenv';
import {
    generateRegistrationOptions,
    verifyRegistrationResponse,
    generateAuthenticationOptions,
    verifyAuthenticationResponse
} from '@simplewebauthn/server';
import type {
    RegistrationResponseJSON,
    AuthenticationResponseJSON
} from '@simplewebauthn/types';

dotenv.config();

const app = express();
app.use(cors());
app.use(express.json());

const PORT = process.env.PORT || 3000;
const RP_ID = process.env.RP_ID || 'example.com';
const ORIGIN = `android:apk-key-hash:${process.env.ANDROID_SHA256_HASH}`; // Critical for Android binding

/**
 * IN-MEMORY DB (Replace with PostgreSQL/Prisma for Production)
 */
const users: Record<string, any> = {};
const challenges: Record<string, string> = {};

/**
 * 1. REGISTRATION - STEP 1: Generate Options
 */
app.post('/register/options', async (req, res) => {
    const { username } = req.body;
    if (!username) return res.status(400).send('Username required');

    const user = users[username] || { id: Buffer.from(username).toString('base64'), username, credentials: [] };
    users[username] = user;

    const options = await generateRegistrationOptions({
        rpName: 'Passkey Demo',
        rpID: RP_ID,
        userID: user.id,
        userName: user.username,
        attestationType: 'none',
        authenticatorSelection: {
            residentKey: 'required',
            userVerification: 'required',
        },
    });

    challenges[user.id] = options.challenge;
    res.json(options);
});

/**
 * 2. REGISTRATION - STEP 2: Verify Response
 */
app.post('/register/verify', async (req, res) => {
    const { username, response }: { username: string, response: RegistrationResponseJSON } = req.body;
    const user = users[username];
    const expectedChallenge = challenges[user.id];

    try {
        const verification = await verifyRegistrationResponse({
            response,
            expectedChallenge,
            expectedOrigin: ORIGIN,
            expectedRPID: RP_ID,
        });

        if (verification.verified && verification.registrationInfo) {
            user.credentials.push(verification.registrationInfo);
            res.json({ success: true });
        } else {
            res.status(400).json({ error: 'Verification failed' });
        }
    } catch (err) {
        res.status(500).json({ error: (err as Error).message });
    }
});

/**
 * 3. AUTHENTICATION - STEP 1: Generate Options
 */
app.post('/login/options', async (req, res) => {
    const { username } = req.body;
    const user = users[username];

    const options = await generateAuthenticationOptions({
        rpID: RP_ID,
        allowCredentials: user?.credentials.map((c: any) => ({
            id: c.credentialID,
            type: 'public-key',
        })),
        userVerification: 'required',
    });

    if (user) challenges[user.id] = options.challenge;
    res.json(options);
});

/**
 * 4. AUTHENTICATION - STEP 2: Verify Response
 */
app.post('/login/verify', async (req, res) => {
    const { username, response }: { username: string, response: AuthenticationResponseJSON } = req.body;
    const user = users[username];
    const expectedChallenge = challenges[user.id];

    try {
        const credential = user.credentials.find((c: any) => c.credentialID === response.id);
        if (!credential) throw new Error('Credential not found');

        const verification = await verifyAuthenticationResponse({
            response,
            expectedChallenge,
            expectedOrigin: ORIGIN,
            expectedRPID: RP_ID,
            authenticator: {
                credentialID: credential.credentialID,
                credentialPublicKey: credential.credentialPublicKey,
                counter: credential.counter,
            },
        });

        if (verification.verified) {
            // Update counter in DB
            credential.counter = verification.authenticationInfo.newCounter;
            res.json({ success: true, token: 'JWT_HERE' });
        } else {
            res.status(400).json({ error: 'Verification failed' });
        }
    } catch (err) {
        res.status(500).json({ error: (err as Error).message });
    }
});

app.listen(PORT, () => console.log(`Server running on http://localhost:${PORT}`));
