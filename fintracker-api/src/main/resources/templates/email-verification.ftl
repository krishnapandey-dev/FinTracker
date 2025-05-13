<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Verify your FinTracker account</title>
</head>
<body style="margin:0;padding:0;background:#0F172A;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;">
  <table width="100%" cellpadding="0" cellspacing="0" style="background:#0F172A;padding:40px 20px;">
    <tr>
      <td align="center">
        <table width="600" cellpadding="0" cellspacing="0" style="background:#1E293B;border-radius:16px;overflow:hidden;max-width:600px;">
          <!-- Header -->
          <tr>
            <td style="background:linear-gradient(135deg,#6366F1,#8B5CF6);padding:40px 40px 30px;text-align:center;">
              <h1 style="color:#FFFFFF;margin:0;font-size:28px;font-weight:700;letter-spacing:-0.5px;">
                💰 FinTracker
              </h1>
              <p style="color:rgba(255,255,255,0.8);margin:8px 0 0;font-size:14px;">Personal Finance Management</p>
            </td>
          </tr>
          <!-- Body -->
          <tr>
            <td style="padding:40px;">
              <h2 style="color:#F1F5F9;margin:0 0 16px;font-size:22px;">Hi ${firstName},</h2>
              <p style="color:#94A3B8;margin:0 0 24px;font-size:16px;line-height:1.6;">
                Welcome to FinTracker! You're one step away from taking control of your finances.
                Please verify your email address to activate your account.
              </p>
              <div style="text-align:center;margin:32px 0;">
                <a href="${verificationUrl}"
                   style="display:inline-block;background:linear-gradient(135deg,#6366F1,#8B5CF6);color:#FFFFFF;
                          text-decoration:none;padding:14px 40px;border-radius:8px;font-size:16px;
                          font-weight:600;letter-spacing:0.3px;">
                  Verify Email Address
                </a>
              </div>
              <p style="color:#64748B;margin:24px 0 0;font-size:14px;line-height:1.6;">
                Or copy and paste this link into your browser:<br/>
                <a href="${verificationUrl}" style="color:#6366F1;word-break:break-all;">${verificationUrl}</a>
              </p>
              <p style="color:#64748B;margin:24px 0 0;font-size:13px;">
                This link expires in 24 hours. If you didn't create a FinTracker account, you can safely ignore this email.
              </p>
            </td>
          </tr>
          <!-- Footer -->
          <tr>
            <td style="background:#0F172A;padding:24px 40px;text-align:center;border-top:1px solid #334155;">
              <p style="color:#475569;margin:0;font-size:13px;">
                &copy; 2024 FinTracker · Built with ❤️ for better financial health
              </p>
            </td>
          </tr>
        </table>
      </td>
    </tr>
  </table>
</body>
</html>
